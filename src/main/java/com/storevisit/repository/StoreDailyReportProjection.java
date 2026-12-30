package com.storevisit.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface StoreDailyReportProjection {
    String getStoreId();

    LocalDate getVisitDate();

    Long getTotalVisits();

    Long getTotalPhotos();

    BigDecimal getYesAnswerShare();


}
