package ru.mediasoft.cityguide.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.mediasoft.cityguide.entity.Review;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByAttractionIdOrderByCreatedAtDesc(Long attractionId);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.attraction.id = :attractionId")
    Double findAverageRatingByAttractionId(@Param("attractionId") Long attractionId);

    long countByAttractionId(Long attractionId);
}
