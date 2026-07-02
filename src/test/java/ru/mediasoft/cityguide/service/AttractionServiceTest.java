package ru.mediasoft.cityguide.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mediasoft.cityguide.dto.AttractionDetailDto;
import ru.mediasoft.cityguide.entity.Attraction;
import ru.mediasoft.cityguide.exception.AttractionNotFoundException;
import ru.mediasoft.cityguide.repository.AttractionRepository;
import ru.mediasoft.cityguide.repository.AttractionSearchRepository;
import ru.mediasoft.cityguide.repository.ReviewRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttractionServiceTest {

    @Mock
    private AttractionRepository attractionRepository;

    @Mock
    private AttractionSearchRepository attractionSearchRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private AttractionService attractionService;

    @Test
    void getById_returnsDetailDto_withAggregatedRating() {
        Attraction attraction = Attraction.builder()
                .id(1L)
                .name("Монумент Ладья")
                .category("MONUMENT")
                .city("Самара")
                .latitude(53.2038)
                .longitude(50.1173)
                .createdAt(LocalDateTime.now())
                .build();

        when(attractionRepository.findById(1L)).thenReturn(Optional.of(attraction));
        when(reviewRepository.findAverageRatingByAttractionId(1L)).thenReturn(4.5);
        when(reviewRepository.countByAttractionId(1L)).thenReturn(2L);

        AttractionDetailDto dto = attractionService.getById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.name()).isEqualTo("Монумент Ладья");
        assertThat(dto.avgRating()).isEqualTo(4.5);
        assertThat(dto.reviewsCount()).isEqualTo(2L);
    }

    @Test
    void getById_throwsNotFound_whenAttractionMissing() {
        when(attractionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attractionService.getById(99L))
                .isInstanceOf(AttractionNotFoundException.class);
    }

    @Test
    void getEntityOrThrow_throwsNotFound_whenMissing() {
        when(attractionRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attractionService.getEntityOrThrow(42L))
                .isInstanceOf(AttractionNotFoundException.class);
    }
}
