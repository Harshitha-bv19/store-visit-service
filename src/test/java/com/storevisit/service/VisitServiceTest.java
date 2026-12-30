package com.storevisit.service;

import com.storevisit.dto.request.AnswerRequest;
import com.storevisit.dto.request.PhotoRequest;
import com.storevisit.dto.request.VisitRequest;
import com.storevisit.exception.VisitConflictException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VisitServiceTest {

    @Autowired
    private VisitService visitService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateVisitSuccessfully() {

        UUID visitId = UUID.randomUUID();

        VisitRequest request = new VisitRequest(
                visitId,
                "STORE-TEST",
                "REP-TEST",
                OffsetDateTime.now(),
                List.of(new PhotoRequest("PHOTO-TEST", 1024L, "a".repeat(64))),
                List.of(new AnswerRequest("Q1", "yes"))
        );

        try {
            boolean created = visitService.createVisit(request);

            assertTrue(created);

            assertEquals(1, jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM visits WHERE visit_id = ?",
                    Integer.class, visitId));

            assertEquals(1, jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM photos WHERE visit_id = ?",
                    Integer.class, visitId));

            assertEquals(1, jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM answers WHERE visit_id = ?",
                    Integer.class, visitId));

            assertEquals(1, jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM visit_analysis WHERE visit_id = ?",
                    Integer.class, visitId));

        } finally {
            jdbcTemplate.update(
                    "DELETE FROM visits WHERE visit_id = ?", visitId);
        }
    }

    @Test
    void shouldThrowConflictForSameVisitIdWithDifferentData() {

        UUID visitId = UUID.randomUUID();

        VisitRequest firstRequest = new VisitRequest(
                visitId,
                "STORE-1",
                "REP-1",
                OffsetDateTime.now(),
                List.of(new PhotoRequest("PHOTO-1", 1024L, "a".repeat(64))),
                List.of(new AnswerRequest("Q1", "yes"))
        );

        VisitRequest secondRequest = new VisitRequest(
                visitId,
                "STORE-2",
                "REP-1",
                firstRequest.capturedAt(),
                List.of(new PhotoRequest("PHOTO-1", 1024L, "a".repeat(64))),
                List.of(new AnswerRequest("Q1", "yes"))
        );

        try {
            assertTrue(visitService.createVisit(firstRequest));

            assertThrows(
                    VisitConflictException.class,
                    () -> visitService.createVisit(secondRequest)
            );

            assertEquals(1, jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM visits WHERE visit_id = ?",
                    Integer.class, visitId));

        } finally {
            jdbcTemplate.update(
                    "DELETE FROM visits WHERE visit_id = ?", visitId);
        }
    }
}