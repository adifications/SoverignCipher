package com.sovereigncipher.dto;

import com.sovereigncipher.entity.CrimeReport;
import com.sovereigncipher.entity.CrimeReport.ReportStatus;
import com.sovereigncipher.entity.CrimeReport.Severity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Outgoing report data. Two factory methods produce either a full admin view
 * or a public tracking view (which hides the full description for privacy).
 */
public record ReportResponse(
    Long          id,
    String        trackingToken,
    String        category,
    Severity      severity,
    LocalDate     incidentDate,
    String        organization,
    String        description,      // null in public tracking responses
    ReportStatus  status,
    LocalDateTime submittedAt,
    LocalDateTime lastUpdatedAt
) {

    /** Full view — used by admin endpoints. */
    public static ReportResponse fromEntity(CrimeReport r) {
        return new ReportResponse(
            r.getId(),
            r.getTrackingToken(),
            r.getCategory(),
            r.getSeverity(),
            r.getIncidentDate(),
            r.getOrganization(),
            r.getDescription(),
            r.getStatus(),
            r.getSubmittedAt(),
            r.getLastUpdatedAt()
        );
    }

    /**
     * Public tracking view — strips description and full timestamps
     * so a reporter can check progress without exposing report content.
     */
    public static ReportResponse publicView(CrimeReport r) {
        return new ReportResponse(
            null,                   // id never exposed publicly
            r.getTrackingToken(),
            r.getCategory(),
            r.getSeverity(),
            r.getIncidentDate(),
            r.getOrganization(),
            null,                   // description hidden
            r.getStatus(),
            null,                   // submittedAt hidden
            r.getLastUpdatedAt()
        );
    }
}
