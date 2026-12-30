package com.storevisit.dto.response;

import com.storevisit.dto.request.AnswerRequest;
import com.storevisit.dto.request.PhotoRequest;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VisitResponse(
        UUID visitId,
        String storeId,
        String repId,
        Instant capturedAt,
        String analysisStatus,
        List<PhotoRequest> photos,
        List<AnswerRequest> answers
) {}