package com.sovereigncipher.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload for POST /api/auth/login
 * Mirrors the three fields in admin-login.html.
 */
public record LoginRequest(
    @NotBlank(message = "Employee ID is required")
    String employeeId,

    @NotBlank(message = "Password is required")
    String password,

    // Department is captured for auditing but not used for authentication logic.
    String department
) {}
