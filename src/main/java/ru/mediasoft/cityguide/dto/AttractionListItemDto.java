package ru.mediasoft.cityguide.dto;

/**
 * Элемент списка результатов поиска достопримечательностей в радиусе.
 */
public record AttractionListItemDto(
        Long id,
        String name,
        String category,
        String city,
        Double latitude,
        Double longitude,
        Double distanceKm,
        Double avgRating,
        Long reviewsCount
) {
}
