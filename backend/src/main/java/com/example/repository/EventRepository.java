package com.example.repository;

import com.example.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {


    Optional<Event> findTopByVideoIdAndEventTypeOrderByTimestampDesc(
            Long videoId,
            String eventType
    );

    // ===== Layer 2: Daily total =====
    @Query("""
        SELECT COUNT(e)
        FROM Event e
        WHERE e.timestamp >= :start
          AND e.timestamp < :end
    """)
    long countDaily(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // ===== Layer 2: Hourly aggregation =====
    @Query("""
        SELECT EXTRACT(HOUR FROM e.timestamp), COUNT(e)
        FROM Event e
        WHERE e.timestamp >= :start
          AND e.timestamp < :end
        GROUP BY EXTRACT(HOUR FROM e.timestamp)
        ORDER BY EXTRACT(HOUR FROM e.timestamp)
    """)
    List<Object[]> countHourly(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // ===== Layer 3: EventType + Hour aggregation =====
    @Query("""
        SELECT e.eventType, EXTRACT(HOUR FROM e.timestamp), COUNT(e)
        FROM Event e
        WHERE e.timestamp >= :start
          AND e.timestamp < :end
        GROUP BY e.eventType, EXTRACT(HOUR FROM e.timestamp)
        ORDER BY e.eventType, EXTRACT(HOUR FROM e.timestamp)
    """)
    List<Object[]> aggregateByTypeAndHour(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
    SELECT
        CASE
            WHEN e.confidence >= 0.8 THEN 'HIGH'
            WHEN e.confidence >= 0.5 THEN 'MEDIUM'
            ELSE 'LOW'
        END,
        COUNT(e)
    FROM Event e
    WHERE e.timestamp >= :start
      AND e.timestamp < :end
    GROUP BY
        CASE
            WHEN e.confidence >= 0.8 THEN 'HIGH'
            WHEN e.confidence >= 0.5 THEN 'MEDIUM'
            ELSE 'LOW'
        END
""")
    List<Object[]> countByConfidenceLevel(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
    SELECT AVG(e.confidence)
    FROM Event e
    WHERE e.timestamp >= :start
      AND e.timestamp < :end
""")
    Double averageConfidence(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

}
