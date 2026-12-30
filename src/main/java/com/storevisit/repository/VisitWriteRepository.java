package com.storevisit.repository;

import com.storevisit.dto.request.VisitRequest;
import lombok.Data;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;


@Repository
@Data
public class VisitWriteRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean insertVisit(VisitRequest request, String hash) {

        String sql = """
        INSERT INTO visits (
            visit_id,
            store_id,
            rep_id,
            captured_at,
            request_hash
        )
        VALUES (?, ?, ?, ?, ?)
        ON CONFLICT (visit_id) DO NOTHING
        """;

        int rows = jdbcTemplate.update(
                sql,
                request.visitId(),
                request.storeId(),
                request.repId(),
                Timestamp.from(request.capturedAt().toInstant()),
                hash
        );

        return rows == 1;
    }

    public void insertPhotos(VisitRequest request) {

        String sql = """
            INSERT INTO photos (
                visit_id, photo_id, size_bytes, sha256
            )
            VALUES (?, ?, ?, ?)
            """;

        for (var photo : request.photos()) {
            jdbcTemplate.update(
                    sql,
                    request.visitId(),
                    photo.photoId(),
                    photo.sizeBytes(),
                    photo.sha256()
            );
        }
    }

    public void insertAnswers(VisitRequest request) {

        String sql = """
            INSERT INTO answers (
                visit_id, question_id, value
            )
            VALUES (?, ?, ?)
            """;

        for (var answer : request.answers()) {
            jdbcTemplate.update(
                    sql,
                    request.visitId(),
                    answer.questionId(),
                    answer.value()
            );
        }
    }

    public String findRequestHash(java.util.UUID visitId) {

        String sql = """
            SELECT request_hash
            FROM visits
            WHERE visit_id = ?
            """;

        return jdbcTemplate.queryForObject(
                sql,
                String.class,
                visitId
        );
    }
}