package com.sovereigncipher.controller;

import com.sovereigncipher.dto.ApiResponse;
import com.sovereigncipher.dto.DashboardStats;
import com.sovereigncipher.dto.ReportResponse;
import com.sovereigncipher.dto.StatusUpdateRequest;
import com.sovereigncipher.service.CrimeReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

/**
 * Secured REST API — requires ROLE_ADMIN (Spring Security session).
 *
 * GET   /api/admin/stats                  Dashboard summary cards
 * GET   /api/admin/reports                Paginated Live Directory
 * GET   /api/admin/reports/{id}           Full single report view
 * PATCH /api/admin/reports/{id}/status    Update case lifecycle status
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final CrimeReportService reportService;

    /**
     * Dashboard summary statistics.
     * Populates the three stat cards in admin-dashboard.html.
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboardStats() {
        DashboardStats stats = reportService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    /**
     * Paginated list of all reports for the Live Directory table.
     *
     * Query params:
     *   page   (0-indexed, default 0)
     *   size   (default 10)
     *   q      (optional full-text search across token, category, org)
     *   status (optional filter: PENDING | ONGOING | SOLVED)
     */
    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<Page<ReportResponse>>> listReports(
            @RequestParam(defaultValue = "0")  int    page,
            @RequestParam(defaultValue = "10") int    size,
            @RequestParam(required = false)    String q,
            @RequestParam(required = false)    String status) {

        // Cap page size to prevent abuse
        int safeSize = Math.min(size, 50);
        Page<ReportResponse> reports = reportService.listReports(page, safeSize, q, status);
        return ResponseEntity.ok(ApiResponse.ok(reports));
    }

    /**
     * Fetch full details of a single report by its database id.
     */
    @GetMapping("/reports/{id}")
    public ResponseEntity<ApiResponse<ReportResponse>> getReport(@PathVariable Long id) {
        try {
            ReportResponse report = reportService.getReportById(id);
            return ResponseEntity.ok(ApiResponse.ok(report));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Update case status.
     * Body: { "status": "ONGOING" }   (PENDING | ONGOING | SOLVED)
     */
    @PatchMapping("/reports/{id}/status")
    public ResponseEntity<ApiResponse<ReportResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {

        try {
            ReportResponse updated = reportService.updateStatus(id, request);
            return ResponseEntity.ok(ApiResponse.ok(updated, "Case status updated successfully"));
        } catch (NoSuchElementException e) {
            return ResponseEntity
                .notFound()
                .<ApiResponse<ReportResponse>>build();
        }
    }
}
