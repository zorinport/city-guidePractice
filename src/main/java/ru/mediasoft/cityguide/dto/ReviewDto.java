package ru.mediasoft.cityguide.dto;

import java.time.LocalDateTime;

public record ReviewDto(
        Long id,
        Long attractionId,
        String userId,
        Integer rating,
        String text,
        LocalDateTime createdAt
) {
}
