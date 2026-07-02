package ru.mediasoft.cityguide.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediasoft.cityguide.entity.Attraction;

public interface AttractionRepository extends JpaRepository<Attraction, Long> {
}
