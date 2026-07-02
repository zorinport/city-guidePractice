package ru.mediasoft.cityguide.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.mediasoft.cityguide.dto.AttractionListItemDto;
import ru.mediasoft.cityguide.dto.AttractionSearchParams;
import ru.mediasoft.cityguide.dto.SortBy;

import java.util.List;

/**
 * Поиск достопримечательностей в заданном радиусе от точки пользователя.
 * <p>
 * Реализован через нативный SQL (formула гаверсинуса) + NamedParameterJdbcTemplate,
 * а не через JPQL/Criteria API — потому что нужно (1) вычислять расстояние прямо
 * в БД, (2) сортировать/фильтровать по этому вычисляемому расстоянию и по агрегату
 * (средней оценке) одновременно, чего JPQL сделать не позволяет без "костылей".
 * Запрос совместим и с PostgreSQL (прод), и с H2 (тесты) — используются только
 * стандартные функции radians/cos/sin/acos/least/greatest.
 */
@Repository
@RequiredArgsConstructor
public class AttractionSearchRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public List<AttractionListItemDto> findNearby(AttractionSearchParams params) {
        MapSqlParameterSource sqlParams = new MapSqlParameterSource()
                .addValue("lat", params.lat())
                .addValue("lon", params.lon())
                .addValue("radiusKm", params.radiusKm())
                .addValue("limit", params.limit());

        StringBuilder sql = new StringBuilder("""
                SELECT
                    a.id            AS id,
                    a.name          AS name,
                    a.category      AS category,
                    a.city          AS city,
                    a.latitude      AS latitude,
                    a.longitude     AS longitude,
                    (6371 * acos(least(1.0, greatest(-1.0,
                        cos(radians(:lat)) * cos(radians(a.latitude)) * cos(radians(a.longitude) - radians(:lon))
                        + sin(radians(:lat)) * sin(radians(a.latitude))
                    )))) AS distance_km,
                    COALESCE(AVG(r.rating), 0) AS avg_rating,
                    COUNT(r.id)                AS reviews_count
                FROM attractions a
                LEFT JOIN reviews r ON r.attraction_id = a.id
                WHERE 1 = 1
                """);

        if (params.category() != null && !params.category().isBlank()) {
            sql.append(" AND UPPER(a.category) = UPPER(:category) \n");
            sqlParams.addValue("category", params.category());
        }

        sql.append("""
                GROUP BY a.id, a.name, a.category, a.city, a.latitude, a.longitude
                HAVING (6371 * acos(least(1.0, greatest(-1.0,
                            cos(radians(:lat)) * cos(radians(a.latitude)) * cos(radians(a.longitude) - radians(:lon))
                            + sin(radians(:lat)) * sin(radians(a.latitude))
                        )))) <= :radiusKm
                """);

        if (params.minRating() != null) {
            sql.append(" AND COALESCE(AVG(r.rating), 0) >= :minRating \n");
            sqlParams.addValue("minRating", params.minRating());
        }

        sql.append(" ORDER BY ")
                .append(params.sortBy() == SortBy.RATING ? "avg_rating DESC" : "distance_km ASC")
                .append(" LIMIT :limit");

        return jdbcTemplate.query(sql.toString(), sqlParams, (rs, rowNum) -> new AttractionListItemDto(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getString("city"),
                rs.getDouble("latitude"),
                rs.getDouble("longitude"),
                rs.getDouble("distance_km"),
                rs.getDouble("avg_rating"),
                rs.getLong("reviews_count")
        ));
    }
}
