package ru.mediasoft.cityguide.dto;

/**
 * Детальная информация о достопримечательности + агрегированная оценка.
 */
public record AttractionDetailDto(
        Long id,
        String name,
        String category,
        String city,
        Double latitude,
        Double longitude,
        Double avgRating,
        Long reviewsCount
) {
}
