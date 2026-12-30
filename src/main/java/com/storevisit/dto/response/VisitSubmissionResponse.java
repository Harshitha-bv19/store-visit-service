package com.storevisit.dto.response;

import java.util.UUID;

public record VisitSubmissionResponse(
        UUID visitId,
        String status,
        String message
) {}