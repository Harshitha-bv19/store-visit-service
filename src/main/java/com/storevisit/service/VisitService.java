package com.storevisit.service;

import com.storevisit.dto.request.AnswerRequest;
import com.storevisit.dto.request.PhotoRequest;
import com.storevisit.dto.request.VisitRequest;
import com.storevisit.dto.response.StoreDailyReportResponse;
import com.storevisit.dto.response.VisitResponse;
import com.storevisit.entity.Visit;
import com.storevisit.entity.VisitAnalysis;
import com.storevisit.exception.VisitNotFoundException;
import com.storevisit.repository.StoreDailyReportProjection;
import com.storevisit.repository.VisitAnalysisRepository;
import com.storevisit.repository.VisitRepository;
import com.storevisit.repository.VisitWriteRepository;
import com.storevisit.exception.VisitConflictException;
import java.io.IOException;
import java.io.Writer;
import java.time.ZoneId;
import java.time.Instant;
import java.time.LocalDate;
import java.util.stream.Stream;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class VisitService {

    private final VisitWriteRepository visitWriteRepository;
    private final VisitRepository visitRepository;
    private final VisitAnalysisRepository visitAnalysisRepository;


    @Transactional
    public boolean createVisit(VisitRequest request) {

        String requestHash = generateRequestHash(request);

        boolean inserted = visitWriteRepository.insertVisit(
                request,
                requestHash
        );

        if (inserted) {
            visitWriteRepository.insertPhotos(request);
            visitWriteRepository.insertAnswers(request);

            Visit visit = visitRepository.findById(request.visitId())
                    .orElseThrow(() ->
                            new VisitNotFoundException("Visit not found"));

            VisitAnalysis analysis = new VisitAnalysis();
            analysis.setVisit(visit);
            analysis.setAnalysisStatus("RECEIVED");
            analysis.setAnalysisMessage(
                    "Visit accepted and waiting for analysis."
            );

            visitAnalysisRepository.save(analysis);

            return true;
        }

        String existingHash =
                visitWriteRepository.findRequestHash(request.visitId());

        if (!existingHash.equals(requestHash)) {
            throw new VisitConflictException(
                    "Visit ID already exists with different data"
            );
        }

        return false;
    }

    private String generateRequestHash(VisitRequest request) {

        try {
            StringBuilder data = new StringBuilder();

            data.append(request.visitId())
                    .append("|")
                    .append(request.storeId())
                    .append("|")
                    .append(request.repId())
                    .append("|")
                    .append(request.capturedAt().toInstant());

            request.photos().stream()
                    .sorted((a, b) ->
                            a.photoId().compareTo(b.photoId()))
                    .forEach(photo -> data.append("|")
                            .append(photo.photoId())
                            .append(":")
                            .append(photo.sizeBytes())
                            .append(":")
                            .append(photo.sha256()));

            request.answers().stream()
                    .sorted((a, b) ->
                            a.questionId().compareTo(b.questionId()))
                    .forEach(answer -> data.append("|")
                            .append(answer.questionId())
                            .append(":")
                            .append(answer.value()));

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    data.toString().getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Unable to generate request hash", e
            );
        }
    }
    @Transactional(readOnly = true)
    public VisitResponse getVisitById(UUID visitId) {

        Visit visit = visitRepository.findById(visitId)
                .orElseThrow(() ->
                        new VisitNotFoundException("Visit not found: " + visitId));

        // Fetch status from visit_analysis table
        String analysisStatus = visitAnalysisRepository
                .findByVisit_VisitId(visitId)
                .map(VisitAnalysis::getAnalysisStatus)
                .orElse("RECEIVED");

        List<PhotoRequest> photos = visit.getPhotos().stream()
                .map(photo -> new PhotoRequest(
                        photo.getPhotoId(),
                        photo.getSizeBytes(),
                        photo.getSha256()))
                .toList();

        List<AnswerRequest> answers = visit.getAnswers().stream()
                .map(answer -> new AnswerRequest(
                        answer.getQuestionId(),
                        answer.getValue()))
                .toList();

        return new VisitResponse(
                visit.getVisitId(),
                visit.getStoreId(),
                visit.getRepId(),
                visit.getCapturedAt(),
                analysisStatus,
                photos,
                answers
        );
    }
    @Transactional(readOnly = true)
    public Page<StoreDailyReportResponse> getDailyReport(
            LocalDate fromDate,
            LocalDate toDate,
            String storeId,
            Pageable pageable) {

        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException(
                    "From date cannot be after to date");
        }

        Page<StoreDailyReportProjection> reportPage =
                visitRepository.getDailyStoreReport(
                        fromDate,
                        toDate,
                        storeId,
                        "Asia/Kolkata",
                        pageable
                );

        return reportPage.map(report ->
                new StoreDailyReportResponse(
                        report.getStoreId(),
                        report.getVisitDate(),
                        report.getTotalVisits(),
                        report.getTotalPhotos(),
                        report.getYesAnswerShare()
                )
        );
    }

    @Transactional(readOnly = true)
    public void exportVisitsCsv(
            LocalDate fromDate,
            LocalDate toDate,
            Writer writer
    ) throws IOException {

        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException(
                    "From date cannot be after to date"
            );
        }

        ZoneId zone = ZoneId.of("Asia/Kolkata");

        Instant from = fromDate.atStartOfDay(zone).toInstant();
        Instant to = toDate.plusDays(1).atStartOfDay(zone).toInstant();

        writer.write("visit_id,store_id,rep_id,captured_at\n");

        try (Stream<Visit> visits =
                     visitRepository.streamVisitsForExport(from, to)) {

            var iterator = visits.iterator();

            while (iterator.hasNext()) {
                Visit visit = iterator.next();

                String row = String.join(",",
                        csvValue(visit.getVisitId().toString()),
                        csvValue(visit.getStoreId()),
                        csvValue(visit.getRepId()),
                        csvValue(visit.getCapturedAt().toString())
                );

                writer.write(row);
                writer.write("\n");
            }
        }

        writer.flush();
    }

    private String csvValue(String value) {
        if (value == null) {
            return "";
        }

        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}