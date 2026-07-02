package ru.mediasoft.cityguide.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mediasoft.cityguide.dto.CreateReviewRequest;
import ru.mediasoft.cityguide.dto.ReviewDto;
import ru.mediasoft.cityguide.entity.Attraction;
import ru.mediasoft.cityguide.entity.Review;
import ru.mediasoft.cityguide.exception.AttractionNotFoundException;
import ru.mediasoft.cityguide.repository.ReviewRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private AttractionService attractionService;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void addReview_savesReview_andReturnsDto() {
        Attraction attraction = Attraction.builder().id(1L).name("Ладья").build();
        when(attractionService.getEntityOrThrow(1L)).thenReturn(attraction);

        Review saved = Review.builder()
                .id(10L)
                .attraction(attraction)
                .userId("user1")
                .rating(5)
                .text("Отлично!")
                .createdAt(LocalDateTime.now())
                .build();
        when(reviewRepository.save(any(Review.class))).thenReturn(saved);

        CreateReviewRequest request = new CreateReviewRequest("user1", 5, "Отлично!");
        ReviewDto dto = reviewService.addReview(1L, request);

        assertThat(dto.id()).isEqualTo(10L);
        assertThat(dto.attractionId()).isEqualTo(1L);
        assertThat(dto.rating()).isEqualTo(5);

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo("user1");
    }

    @Test
    void addReview_throwsNotFound_whenAttractionMissing() {
        when(attractionService.getEntityOrThrow(999L))
                .thenThrow(new AttractionNotFoundException(999L));

        CreateReviewRequest request = new CreateReviewRequest("user1", 3, null);

        assertThatThrownBy(() -> reviewService.addReview(999L, request))
                .isInstanceOf(AttractionNotFoundException.class);

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void getReviews_returnsMappedList() {
        Attraction attraction = Attraction.builder().id(1L).build();
        when(attractionService.getEntityOrThrow(1L)).thenReturn(attraction);

        Review r1 = Review.builder().id(1L).attraction(attraction).userId("u1").rating(4).createdAt(LocalDateTime.now()).build();
        Review r2 = Review.builder().id(2L).attraction(attraction).userId("u2").rating(2).createdAt(LocalDateTime.now()).build();
        when(reviewRepository.findByAttractionIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(r1, r2));

        List<ReviewDto> result = reviewService.getReviews(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).userId()).isEqualTo("u1");
    }
}
