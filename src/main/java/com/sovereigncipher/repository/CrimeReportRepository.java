package com.sovereigncipher.repository;

import com.sovereigncipher.entity.CrimeReport;
import com.sovereigncipher.entity.CrimeReport.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access layer for {@link CrimeReport}.
 * All reporter-identity-free; queries work on tokens and statuses only.
 */
@Repository
public interface CrimeReportRepository extends JpaRepository<CrimeReport, Long> {

    /** Lookup by the public-facing tracking token. */
    Optional<CrimeReport> findByTrackingToken(String trackingToken);

    /** Used to guard against (astronomically unlikely) token collisions. */
    boolean existsByTrackingToken(String trackingToken);

    /** Dashboard stat queries — JPA derives COUNT from enum name. */
    long countByStatus(ReportStatus status);

    /** Paginated list for the admin Live Directory table. */
    Page<CrimeReport> findAllByOrderBySubmittedAtDesc(Pageable pageable);

    /** Optional: filter by status for admin filtering. */
    Page<CrimeReport> findByStatusOrderBySubmittedAtDesc(ReportStatus status, Pageable pageable);

    /** Full-text search across token, category, and organization for the admin search bar. */
    @Query("""
        SELECT r FROM CrimeReport r
        WHERE LOWER(r.trackingToken) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(r.category)      LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(r.organization)  LIKE LOWER(CONCAT('%', :query, '%'))
        ORDER BY r.submittedAt DESC
        """)
    Page<CrimeReport> searchReports(String query, Pageable pageable);
}
