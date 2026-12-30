package com.storevisit.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record VisitRequest(

        @NotNull(message = "Visit ID is required")
        UUID visitId,

        @NotBlank(message = "Store ID is required")
        @Size(max = 50)
        String storeId,

        @NotBlank(message = "Rep ID is required")
        @Size(max = 50)
        String repId,

        @NotNull(message = "Captured timestamp is required")
        OffsetDateTime capturedAt,

        @NotNull(message = "Photos list is required")
        @Valid
        List<PhotoRequest> photos,

        @NotNull(message = "Answers list is required")
        @Valid
        List<AnswerRequest> answers

) {}