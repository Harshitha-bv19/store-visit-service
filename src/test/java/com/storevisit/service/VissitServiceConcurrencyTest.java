package com.storevisit.service;

import com.storevisit.dto.request.AnswerRequest;
import com.storevisit.dto.request.PhotoRequest;
import com.storevisit.dto.request.VisitRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class VisitServiceConcurrencyTest {

    @Autowired
    private VisitService visitService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateOnlyOneVisitForConcurrentDuplicateRequests()
            throws Exception {

        UUID visitId = UUID.randomUUID();

        VisitRequest request = new VisitRequest(
                visitId,
                "STORE-CONCURRENT",
                "REP-CONCURRENT",
                OffsetDateTime.now(),
                List.of(
                        new PhotoRequest(
                                "PHOTO-1",
                                1024L,
                                "a".repeat(64)
                        )
                ),
                List.of(
                        new AnswerRequest("Q1", "yes")
                )
        );

        int numberOfThreads = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfThreads);

        CountDownLatch ready =
                new CountDownLatch(numberOfThreads);

        CountDownLatch start =
                new CountDownLatch(1);

        List<Future<Boolean>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < numberOfThreads; i++) {

                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    return visitService.createVisit(request);
                }));
            }

            ready.await();
            start.countDown();

            int createdCount = 0;
            int duplicateCount = 0;

            for (Future<Boolean> future : futures) {
                if (future.get()) {
                    createdCount++;
                } else {
                    duplicateCount++;
                }
            }

            assertEquals(1, createdCount);
            assertEquals(9, duplicateCount);

            Integer databaseCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM visits WHERE visit_id = ?",
                    Integer.class,
                    visitId
            );

            assertEquals(1, databaseCount);

        } finally {
            executor.shutdownNow();

            jdbcTemplate.update(
                    "DELETE FROM visits WHERE visit_id = ?",
                    visitId
            );
        }
    }
}