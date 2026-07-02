package ru.mediasoft.cityguide.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReviewRequest(

        @NotBlank(message = "userId обязателен")
        String userId,

        @NotNull(message = "rating обязателен")
        @Min(value = 1, message = "rating должен быть от 1 до 5")
        @Max(value = 5, message = "rating должен быть от 1 до 5")
        Integer rating,

        @Size(max = 2000, message = "текст отзыва не может превышать 2000 символов")
        String text
) {
}
