package ru.mediasoft.cityguide.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mediasoft.cityguide.dto.AttractionDetailDto;
import ru.mediasoft.cityguide.dto.AttractionListItemDto;
import ru.mediasoft.cityguide.dto.AttractionSearchParams;
import ru.mediasoft.cityguide.entity.Attraction;
import ru.mediasoft.cityguide.exception.AttractionNotFoundException;
import ru.mediasoft.cityguide.repository.AttractionRepository;
import ru.mediasoft.cityguide.repository.AttractionSearchRepository;
import ru.mediasoft.cityguide.repository.ReviewRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttractionService {

    private final AttractionRepository attractionRepository;
    private final AttractionSearchRepository attractionSearchRepository;
    private final ReviewRepository reviewRepository;

    public List<AttractionListItemDto> search(AttractionSearchParams params) {
        return attractionSearchRepository.findNearby(params);
    }

    public AttractionDetailDto getById(Long id) {
        Attraction attraction = attractionRepository.findById(id)
                .orElseThrow(() -> new AttractionNotFoundException(id));

        Double avgRating = reviewRepository.findAverageRatingByAttractionId(id);
        long reviewsCount = reviewRepository.countByAttractionId(id);

        return new AttractionDetailDto(
                attraction.getId(),
                attraction.getName(),
                attraction.getCategory(),
                attraction.getCity(),
                attraction.getLatitude(),
                attraction.getLongitude(),
                avgRating,
                reviewsCount
        );
    }

    /**
     * Используется другими сервисами (например, ReviewService), чтобы убедиться,
     * что достопримечательность существует, прежде чем добавлять к ней отзыв.
     */
    public Attraction getEntityOrThrow(Long id) {
        return attractionRepository.findById(id)
                .orElseThrow(() -> new AttractionNotFoundException(id));
    }
}
