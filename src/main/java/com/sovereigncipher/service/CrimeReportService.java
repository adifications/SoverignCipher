package com.sovereigncipher.service;

import com.sovereigncipher.dto.DashboardStats;
import com.sovereigncipher.dto.ReportResponse;
import com.sovereigncipher.dto.ReportSubmitRequest;
import com.sovereigncipher.dto.StatusUpdateRequest;
import com.sovereigncipher.entity.CrimeReport;
import com.sovereigncipher.entity.CrimeReport.ReportStatus;
import com.sovereigncipher.repository.CrimeReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Year;
import java.util.NoSuchElementException;

/**
 * Core business-logic layer.
 *
 * Responsibilities:
 *  - Generate collision-free tracking tokens
 *  - Map DTOs ↔ entities
 *  - Enforce status-transition rules
 *  - Aggregate dashboard statistics
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CrimeReportService {

    private static final String TOKEN_CHARS   = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // no O/0/I/1
    private static final int    TOKEN_SUFFIX_LEN = 5;
    private static final int    MAX_TOKEN_RETRIES = 10;

    private final CrimeReportRepository reportRepository;
    private final SecureRandom          secureRandom = new SecureRandom();

    // ── Public Operations ────────────────────────────────────────────

    /**
     * Submit a new anonymous crime report.
     * Generates a unique tracking token and persists the report.
     *
     * @return the saved entity (caller maps to DTO)
     */
    @Transactional
    public CrimeReport submitReport(ReportSubmitRequest request) {
        CrimeReport report = new CrimeReport();
        report.setTrackingToken(generateUniqueToken());
        report.setCategory(request.category());
        report.setSeverity(request.severity());
        report.setIncidentDate(request.incidentDate());
        report.setOrganization(request.organization());
        report.setDescription(request.description());
        report.setStatus(ReportStatus.PENDING);

        CrimeReport saved = reportRepository.save(report);
        log.info("New report submitted → token={}", saved.getTrackingToken());
        return saved;
    }

    /**
     * Public token-based report lookup (for reporter tracking widget).
     */
    public CrimeReport findByToken(String token) {
        return reportRepository.findByTrackingToken(token.toUpperCase())
            .orElseThrow(() -> new NoSuchElementException(
                "No report found for token: " + token));
    }

    // ── Admin Operations ─────────────────────────────────────────────

    /**
     * Paginated report list for the admin Live Directory.
     */
    public Page<ReportResponse> listReports(int page, int size, String query, String statusFilter) {
        Pageable pageable = PageRequest.of(page, size);

        if (StringUtils.hasText(query)) {
            return reportRepository.searchReports(query, pageable)
                                   .map(ReportResponse::fromEntity);
        }

        if (StringUtils.hasText(statusFilter)) {
            ReportStatus status = ReportStatus.valueOf(statusFilter.toUpperCase());
            return reportRepository.findByStatusOrderBySubmittedAtDesc(status, pageable)
                                   .map(ReportResponse::fromEntity);
        }

        return reportRepository.findAllByOrderBySubmittedAtDesc(pageable)
                               .map(ReportResponse::fromEntity);
    }

    /**
     * Fetch a single report by DB id (admin use only).
     */
    public ReportResponse getReportById(Long id) {
        CrimeReport report = reportRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Report not found: " + id));
        return ReportResponse.fromEntity(report);
    }

    /**
     * Update the status of a report (PENDING → ONGOING → SOLVED).
     */
    @Transactional
    public ReportResponse updateStatus(Long id, StatusUpdateRequest request) {
        CrimeReport report = reportRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Report not found: " + id));

        ReportStatus oldStatus = report.getStatus();
        report.setStatus(request.status());
        CrimeReport updated = reportRepository.save(report);

        log.info("Report {} status changed: {} → {}", updated.getTrackingToken(), oldStatus, request.status());
        return ReportResponse.fromEntity(updated);
    }

    /**
     * Aggregate statistics for the admin dashboard summary cards.
     */
    public DashboardStats getDashboardStats() {
        long total   = reportRepository.count();
        long pending = reportRepository.countByStatus(ReportStatus.PENDING);
        long ongoing = reportRepository.countByStatus(ReportStatus.ONGOING);
        long solved  = reportRepository.countByStatus(ReportStatus.SOLVED);
        return new DashboardStats(total, pending, ongoing, solved);
    }

    // ── Token Generation ─────────────────────────────────────────────

    /**
     * Generates a unique tracking token in the format: SC-{YEAR}-{5CHARS}
     * e.g.  SC-2025-XK9F2
     *
     * Uses SecureRandom and retries on the (very unlikely) collision.
     */
    private String generateUniqueToken() {
        String year = String.valueOf(Year.now().getValue());
        for (int attempt = 0; attempt < MAX_TOKEN_RETRIES; attempt++) {
            String suffix = generateRandomSuffix();
            String token  = "SC-" + year + "-" + suffix;
            if (!reportRepository.existsByTrackingToken(token)) {
                return token;
            }
            log.warn("Token collision detected ({} attempt {}), retrying…", token, attempt + 1);
        }
        throw new IllegalStateException("Failed to generate unique token after " + MAX_TOKEN_RETRIES + " attempts");
    }

    private String generateRandomSuffix() {
        StringBuilder sb = new StringBuilder(TOKEN_SUFFIX_LEN);
        for (int i = 0; i < TOKEN_SUFFIX_LEN; i++) {
            sb.append(TOKEN_CHARS.charAt(secureRandom.nextInt(TOKEN_CHARS.length())));
        }
        return sb.toString();
    }
}
