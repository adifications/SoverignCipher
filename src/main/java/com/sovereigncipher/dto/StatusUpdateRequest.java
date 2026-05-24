package com.sovereigncipher.dto;

import com.sovereigncipher.entity.CrimeReport.ReportStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Payload for PATCH /api/admin/reports/{id}/status
 * Allows an admin to move a case through its lifecycle.
 */
public record StatusUpdateRequest(
    @NotNull(message = "New status is required")
    ReportStatus status
) {}
