package com.storevisit.controller;

import com.storevisit.dto.request.VisitRequest;
import com.storevisit.dto.response.VisitResponse;
import com.storevisit.dto.response.VisitSubmissionResponse;
import com.storevisit.service.VisitService;

import jakarta.validation.Valid;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/visits")
public class VisitController {

    private final VisitService visitService;


    @PostMapping
    public ResponseEntity<VisitSubmissionResponse> submitVisit(
            @Valid @RequestBody VisitRequest request) {

        boolean created = visitService.createVisit(request);

        if (created) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new VisitSubmissionResponse(
                            request.visitId(),
                            "CREATED",
                            "Visit created successfully"
                    ));
        }

        return ResponseEntity
                .ok(new VisitSubmissionResponse(
                        request.visitId(),
                        "DUPLICATE",
                        "Visit already exists with identical data"
                ));
    }

    @GetMapping("/{visitId}")
    public ResponseEntity<VisitResponse> getVisitById(
            @PathVariable UUID visitId) {

        VisitResponse response = visitService.getVisitById(visitId);

        return ResponseEntity.ok(response);
    }
}