package com.storevisit.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AnswerRequest(

        @NotBlank(message = "Question ID is required")
        String questionId,

        @NotBlank(message = "Answer value is required")
        String value

) {}