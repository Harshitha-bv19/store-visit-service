package com.storevisit.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Pattern;

public record PhotoRequest(

        @NotBlank(message = "Photo ID is required")
        String photoId,

        @NotNull(message = "Photo size is required")
        @PositiveOrZero(message = "Photo size cannot be negative")
        Long sizeBytes,

        @NotBlank(message = "SHA-256 is required")
        @Pattern(
                regexp = "^[a-fA-F0-9]{64}$",
                message = "SHA-256 must contain exactly 64 hexadecimal characters"
        )
        String sha256

) {}