package ru.mediasoft.cityguide.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mediasoft.cityguide.dto.CreateReviewRequest;
import ru.mediasoft.cityguide.dto.ReviewDto;
import ru.mediasoft.cityguide.service.ReviewService;

import java.util.List;

@RestController
@RequestMapping("/api/attractions/{attractionId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * Оставить отзыв и/или оценку (1-5) достопримечательности.
     * Поле text опционально — так поддерживается и "просто оценка",
     * и "оценка с текстовым отзывом".
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto addReview(
            @PathVariable Long attractionId,
            @Valid @RequestBody CreateReviewRequest request
    ) {
        return reviewService.addReview(attractionId, request);
    }

    /**
     * Список отзывов о конкретной достопримечательности.
     */
    @GetMapping
    public List<ReviewDto> getReviews(@PathVariable Long attractionId) {
        return reviewService.getReviews(attractionId);
    }
}
