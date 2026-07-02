package ru.mediasoft.cityguide.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.mediasoft.cityguide.dto.AttractionListItemDto;
import ru.mediasoft.cityguide.dto.AttractionSearchParams;
import ru.mediasoft.cityguide.dto.SortBy;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Использует реальный контекст Spring Boot + H2 (см. src/test/resources/application.yml),
 * миграции Liquibase применяются автоматически, включая демо-данные из 002-seed-data.xml.
 * Проверяем ключевую бизнес-логику: формулу гаверсинуса, фильтры и сортировку.
 */
@SpringBootTest
class AttractionSearchRepositoryTest {

    @Autowired
    private AttractionSearchRepository searchRepository;

    // Координаты точки в центре Самары — рядом с сид-достопримечательностями
    private static final double SAMARA_LAT = 53.1930;
    private static final double SAMARA_LON = 50.1000;

    @Test
    void findNearby_excludesAttractionsOutsideRadius() {
        AttractionSearchParams params = new AttractionSearchParams(
                SAMARA_LAT, SAMARA_LON, 10, null, null, 10, SortBy.DISTANCE
        );

        List<AttractionListItemDto> result = searchRepository.findNearby(params);

        // Красная площадь (Москва) не должна попасть в радиус 10 км от Самары
        assertThat(result).extracting(AttractionListItemDto::name)
                .doesNotContain("Красная площадь");
        assertThat(result).isNotEmpty();
    }

    @Test
    void findNearby_sortsByDistanceAscending_byDefault() {
        AttractionSearchParams params = new AttractionSearchParams(
                SAMARA_LAT, SAMARA_LON, 50, null, null, 10, SortBy.DISTANCE
        );

        List<AttractionListItemDto> result = searchRepository.findNearby(params);

        List<Double> distances = result.stream().map(AttractionListItemDto::distanceKm).toList();
        assertThat(distances).isSorted();
    }

    @Test
    void findNearby_filtersByCategory() {
        AttractionSearchParams params = new AttractionSearchParams(
                SAMARA_LAT, SAMARA_LON, 50, "PARK", null, 10, SortBy.DISTANCE
        );

        List<AttractionListItemDto> result = searchRepository.findNearby(params);

        assertThat(result).allMatch(a -> a.category().equalsIgnoreCase("PARK"));
        assertThat(result).extracting(AttractionListItemDto::name).contains("Струковский сад");
    }

    @Test
    void findNearby_filtersByMinRating() {
        AttractionSearchParams params = new AttractionSearchParams(
                SAMARA_LAT, SAMARA_LON, 50, null, 4.0, 10, SortBy.DISTANCE
        );

        List<AttractionListItemDto> result = searchRepository.findNearby(params);

        // Только "Монумент Ладья" имеет среднюю оценку >= 4 (отзывы 5 и 4 -> avg 4.5)
        assertThat(result).extracting(AttractionListItemDto::name).contains("Монумент Ладья");
        assertThat(result).allMatch(a -> a.avgRating() >= 4.0);
    }

    @Test
    void findNearby_respectsLimit() {
        AttractionSearchParams params = new AttractionSearchParams(
                SAMARA_LAT, SAMARA_LON, 50, null, null, 2, SortBy.DISTANCE
        );

        List<AttractionListItemDto> result = searchRepository.findNearby(params);

        assertThat(result).hasSizeLessThanOrEqualTo(2);
    }
}
