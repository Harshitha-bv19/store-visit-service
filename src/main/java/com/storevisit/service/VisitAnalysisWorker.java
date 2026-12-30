package com.storevisit.service;

import com.storevisit.entity.VisitAnalysis;
import com.storevisit.repository.VisitAnalysisRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@AllArgsConstructor
@Slf4j
public class VisitAnalysisWorker {

    private final VisitAnalysisRepository visitAnalysisRepository;

    @Scheduled(fixedDelay = 9000)
    @Transactional
    public void processPendingVisits() {

        List<VisitAnalysis> pendingVisits =
                visitAnalysisRepository
                        .findTop10ByAnalysisStatusOrderByCreatedAtAsc(
                                "RECEIVED"
                        );

        for (VisitAnalysis analysis : pendingVisits) {

            try {
                analysis.setAnalysisStatus("PROCESSING");

                // Simple analysis: verify the visit is available.
                if (analysis.getVisit() != null) {
                    analysis.setAnalysisStatus("ANALYSED");
                    analysis.setAnalysisMessage(
                            "Visit analysis completed successfully."
                    );
                } else {
                    throw new IllegalStateException(
                            "Visit details not found."
                    );
                }

            } catch (Exception e) {

                analysis.setAnalysisStatus("FAILED");
                analysis.setAnalysisMessage(
                        "Analysis failed: " + e.getMessage()
                );

                log.error(
                        "Analysis failed for visit ID: {}",
                        analysis.getVisit().getVisitId(),
                        e
                );
            }
        }

        visitAnalysisRepository.saveAll(pendingVisits);
    }
}