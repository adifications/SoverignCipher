package com.sovereigncipher.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Core domain entity representing a single anonymously-submitted crime report.
 *
 * The reporter's identity is NEVER stored — only the report content
 * and a randomly-generated tracking token are persisted.
 */
@Entity
@Table(name = "crime_reports", indexes = {
    @Index(name = "idx_tracking_token", columnList = "trackingToken", unique = true),
    @Index(name = "idx_status",         columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
public class CrimeReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique token issued to the reporter (e.g. SC-2025-XK9F2).
     * This is the only handle the reporter has to track their report.
     */
    @Column(nullable = false, unique = true, length = 20)
    private String trackingToken;

    /** Broad crime / incident category selected by the reporter. */
    @NotBlank
    @Column(nullable = false, length = 100)
    private String category;

    /** Perceived severity as chosen by the reporter. */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Severity severity;

    /** Date the incident occurred (not when it was reported). */
    @NotNull
    @Column(nullable = false)
    private LocalDate incidentDate;

    /**
     * Organisation, jurisdiction, or physical location of the incident.
     * Named 'organization' to match the HTML form field name="organization".
     */
    @NotBlank
    @Column(nullable = false, length = 500)
    private String organization;

    /** Full narrative description provided by the reporter. */
    @NotBlank
    @Column(nullable = false, length = 10_000)
    private String description;

    /** Investigation lifecycle state — managed exclusively by admin users. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ReportStatus status = ReportStatus.PENDING;

    /** Server-side timestamp of submission — never exposed to the reporter. */
    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    /** Timestamp of the last status change. */
    private LocalDateTime lastUpdatedAt;

    // ── Lifecycle hooks ──────────────────────────────────────────────

    @PrePersist
    void onPersist() {
        this.submittedAt    = LocalDateTime.now();
        this.lastUpdatedAt  = this.submittedAt;
    }

    @PreUpdate
    void onUpdate() {
        this.lastUpdatedAt = LocalDateTime.now();
    }

    // ── Nested Enums ─────────────────────────────────────────────────

    public enum Severity {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum ReportStatus {
        /** Report received, not yet assigned. */
        PENDING,
        /** Actively being investigated. */
        ONGOING,
        /** Case closed / resolved. */
        SOLVED
    }
}
