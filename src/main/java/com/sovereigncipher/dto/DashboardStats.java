package com.sovereigncipher.dto;

/**
 * Dashboard statistics returned by GET /api/admin/stats.
 * Directly mapped to the three summary cards in admin-dashboard.html.
 */
public record DashboardStats(
    long totalReports,
    long pendingCases,
    long ongoingCases,
    long solvedCases
) {}
