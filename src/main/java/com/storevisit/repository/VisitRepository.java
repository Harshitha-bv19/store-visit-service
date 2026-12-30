package com.storevisit.repository;

import com.storevisit.entity.Visit;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Stream;

public interface VisitRepository extends JpaRepository<Visit, UUID> {
    @Query(value = """
    WITH visit_metrics AS (
        SELECT
            v.visit_id,
            v.store_id,
            (v.captured_at AT TIME ZONE :reportZone)::date AS visit_date,
            COALESCE(p.photo_count, 0) AS photo_count,
            COALESCE(a.q1_total, 0) AS q1_total,
            COALESCE(a.q1_yes, 0) AS q1_yes
        FROM visits v
        LEFT JOIN (
            SELECT visit_id, COUNT(*) AS photo_count
            FROM photos
            GROUP BY visit_id
        ) p ON p.visit_id = v.visit_id
        LEFT JOIN (
            SELECT
                visit_id,
                COUNT(*) AS q1_total,
                COUNT(*) FILTER (
                    WHERE LOWER(TRIM(value)) = 'yes'
                ) AS q1_yes
            FROM answers
            WHERE question_id = 'Q1'
            GROUP BY visit_id
        ) a ON a.visit_id = v.visit_id
        WHERE v.captured_at >=
            (CAST(:fromDate AS date)::timestamp AT TIME ZONE :reportZone)
          AND v.captured_at <
            ((CAST(:toDate AS date) + 1)::timestamp AT TIME ZONE :reportZone)
          AND (:storeId IS NULL OR v.store_id = :storeId)
    )
    SELECT
        store_id AS "storeId",
        visit_date AS "visitDate",
        COUNT(*) AS "totalVisits",
        SUM(photo_count) AS "totalPhotos",
        COALESCE(
            SUM(q1_yes)::numeric / NULLIF(SUM(q1_total), 0),
            0
        ) AS "yesAnswerShare"
    FROM visit_metrics
    GROUP BY store_id, visit_date
    ORDER BY visit_date, store_id
    """,
            countQuery = """
                     SELECT COUNT(DISTINCT (
                            v.store_id,
                            (v.captured_at AT TIME ZONE :reportZone)::date
                        ))
                        FROM visits v
                        WHERE v.captured_at >=
                            (CAST(:fromDate AS date)::timestamp AT TIME ZONE :reportZone)
                          AND v.captured_at <
                            ((CAST(:toDate AS date) + 1)::timestamp AT TIME ZONE :reportZone)
                          AND (:storeId IS NULL OR v.store_id = :storeId)
    """,
            nativeQuery = true)
    Page<StoreDailyReportProjection> getDailyStoreReport(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("storeId") String storeId,
            @Param("reportZone") String reportZone,
            Pageable pageable
    );

    @Query("""
    SELECT v
    FROM Visit v
    WHERE v.capturedAt >= :from
      AND v.capturedAt < :to
    ORDER BY v.visitId
""")
    @QueryHints(value = {
            @QueryHint(name = "org.hibernate.fetchSize", value = "1000")
    })
    Stream<Visit> streamVisitsForExport(
            @Param("from") Instant from,
            @Param("to") Instant to
    );
}
