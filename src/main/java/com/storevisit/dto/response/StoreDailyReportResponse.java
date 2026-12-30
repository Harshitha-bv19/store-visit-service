package com.storevisit.dto.response;

import java.time.LocalDate;
import java.math.BigDecimal;

public record StoreDailyReportResponse(
        String storeId,
        LocalDate visitDate,
        long totalVisits,
        long totalPhotos,
        BigDecimal yesAnswerShare
) {}