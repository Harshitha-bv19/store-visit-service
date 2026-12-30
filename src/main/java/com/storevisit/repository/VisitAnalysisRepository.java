package com.storevisit.repository;

import com.storevisit.entity.VisitAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VisitAnalysisRepository
        extends JpaRepository<VisitAnalysis, Long> {

    Optional<VisitAnalysis> findByVisit_VisitId(UUID visitId);
    List<VisitAnalysis> findTop10ByAnalysisStatusOrderByCreatedAtAsc(
            String analysisStatus
    );
}