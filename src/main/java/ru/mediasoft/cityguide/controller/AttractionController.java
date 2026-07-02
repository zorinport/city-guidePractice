package ru.mediasoft.cityguide.controller;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.mediasoft.cityguide.dto.*;
import ru.mediasoft.cityguide.service.AttractionService;

import java.util.List;

@RestController
@RequestMapping("/api/attractions")
@RequiredArgsConstructor
@Validated
public class AttractionController {

    private final AttractionService attractionService;

    /**
     * Список достопримечательностей в радиусе от пользователя,
     * с опциональной фильтрацией по категории и/или средней оценке.
     * По умолчанию: до 10 объектов, отсортированных по близости.
     */
    @GetMapping
    public List<AttractionListItemDto> search(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "5") @Positive double radiusKm,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DecimalMin("1") @DecimalMax("5") Double minRating,
            @RequestParam(defaultValue = "10") @Positive @Max(100) int limit,
            @RequestParam(defaultValue = "DISTANCE") SortBy sortBy
    ) {
        AttractionSearchParams params = new AttractionSearchParams(
                lat, lon, radiusKm, category, minRating, limit, sortBy
        );
        return attractionService.search(params);
    }

    /**
     * Информация о конкретной достопримечательности + средняя оценка.
     */
    @GetMapping("/{id}")
    public AttractionDetailDto getOne(@PathVariable Long id) {
        return attractionService.getById(id);
    }
}
