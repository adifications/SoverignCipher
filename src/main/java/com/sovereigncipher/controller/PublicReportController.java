package com.sovereigncipher.controller;

import com.sovereigncipher.dto.ApiResponse;
import com.sovereigncipher.dto.ReportResponse;
import com.sovereigncipher.dto.ReportSubmitRequest;
import com.sovereigncipher.entity.CrimeReport;
import com.sovereigncipher.service.CrimeReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

/**
 * Public REST API — no authentication required.
 *
 * POST /api/reports          Submit anonymous crime report → returns tracking token
 * GET  /api/reports/{token}  Track a report's status by its token (public view)
 */
@Slf4j
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class PublicReportController {

    private final CrimeReportService reportService;

    /**
     * Submit a new anonymous crime report.
     *
     * Consumed by reporter.html — JavaScript sends JSON body, receives:
     * {
     *   "success": true,
     *   "data": {
     *     "trackingToken": "SC-2025-XK9F2",
     *     "status": "PENDING",
     *     ...
     *   }
     * }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ReportResponse>> submitReport(
            @Valid @RequestBody ReportSubmitRequest request) {

        CrimeReport saved     = reportService.submitReport(request);
        ReportResponse response = ReportResponse.fromEntity(saved);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.ok(response, "Report submitted successfully. Save your tracking token."));
    }

    /**
     * Public token-based status lookup.
     * Reporter uses this to check if their case is PENDING / ONGOING / SOLVED.
     * Description is intentionally omitted from the public view.
     */
    @GetMapping("/{token}")
    public ResponseEntity<ApiResponse<ReportResponse>> trackReport(
            @PathVariable String token) {

        try {
            CrimeReport report   = reportService.findByToken(token);
            ReportResponse view  = ReportResponse.publicView(report);
            return ResponseEntity.ok(ApiResponse.ok(view));
        } catch (NoSuchElementException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("No report found for token: " + token));
        }
    }
}
