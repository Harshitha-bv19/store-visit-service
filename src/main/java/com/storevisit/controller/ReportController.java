package com.storevisit.controller;

import com.storevisit.dto.response.StoreDailyReportResponse;
import com.storevisit.service.VisitService;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/reports")
@AllArgsConstructor
public class ReportController {

    private final VisitService visitService;

    @GetMapping("/store-daily")
    public ResponseEntity<Page<StoreDailyReportResponse>> getDailyReport(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,

            @RequestParam(required = false)
            String storeId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<StoreDailyReportResponse> report =
                visitService.getDailyReport(
                        from, to, storeId, pageable);

        return ResponseEntity.ok(report);
    }
}