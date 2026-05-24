package com.sovereigncipher.dto;

import com.sovereigncipher.entity.CrimeReport.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Incoming payload from reporter.html → POST /api/reports
 *
 * Uses Java 21 Records — immutable, compact, and serializable by Jackson.
 */
public record ReportSubmitRequest(

    @NotBlank(message = "Category is required")
    @Size(max = 100, message = "Category must be under 100 characters")
    String category,

    @NotNull(message = "Severity level is required")
    Severity severity,

    @NotNull(message = "Incident date is required")
    @PastOrPresent(message = "Incident date cannot be in the future")
    LocalDate incidentDate,

    @NotBlank(message = "Organization or location is required")
    @Size(max = 500, message = "Organization/location must be under 500 characters")
    String organization,

    @NotBlank(message = "Description is required")
    @Size(min = 20, max = 10_000, message = "Description must be between 20 and 10,000 characters")
    String description

) {}
