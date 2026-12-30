package com.storevisit.controller;

import com.storevisit.service.VisitService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@AllArgsConstructor
@RequestMapping("/exports")
public class VisitExportController {

    private final VisitService visitService;

    @GetMapping(
            value = "/visits.csv",
            produces = "text/csv"
    )
    public void exportVisitsCsv(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,

            HttpServletResponse response
    ) throws IOException {

        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");

        response.setHeader(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=visits.csv"
        );

        visitService.exportVisitsCsv(
                from,
                to,
                response.getWriter()
        );
    }
}