package ru.mediasoft.cityguide.dto;

public record AttractionSearchParams(
        double lat,
        double lon,
        double radiusKm,
        String category,
        Double minRating,
        int limit,
        SortBy sortBy
) {
}
