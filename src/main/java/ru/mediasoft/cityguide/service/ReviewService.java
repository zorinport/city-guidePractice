package ru.mediasoft.cityguide.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mediasoft.cityguide.dto.CreateReviewRequest;
import ru.mediasoft.cityguide.dto.ReviewDto;
import ru.mediasoft.cityguide.entity.Attraction;
import ru.mediasoft.cityguide.entity.Review;
import ru.mediasoft.cityguide.repository.ReviewRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final AttractionService attractionService;

    public ReviewDto addReview(Long attractionId, CreateReviewRequest request) {
        Attraction attraction = attractionService.getEntityOrThrow(attractionId);

        Review review = Review.builder()
                .attraction(attraction)
                .userId(request.userId())
                .rating(request.rating())
                .text(request.text())
                .build();

        Review saved = reviewRepository.save(review);
        return toDto(saved);
    }

    public List<ReviewDto> getReviews(Long attractionId) {
        // бросит AttractionNotFoundException, если достопримечательности не существует
        attractionService.getEntityOrThrow(attractionId);

        return reviewRepository.findByAttractionIdOrderByCreatedAtDesc(attractionId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private ReviewDto toDto(Review review) {
        return new ReviewDto(
                review.getId(),
                review.getAttraction().getId(),
                review.getUserId(),
                review.getRating(),
                review.getText(),
                review.getCreatedAt()
        );
    }
}
