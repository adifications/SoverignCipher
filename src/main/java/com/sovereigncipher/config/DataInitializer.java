package com.sovereigncipher.config;

import com.sovereigncipher.entity.CrimeReport;
import com.sovereigncipher.entity.CrimeReport.ReportStatus;
import com.sovereigncipher.entity.CrimeReport.Severity;
import com.sovereigncipher.repository.CrimeReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds the H2 in-memory database with realistic demo data on every startup.
 *
 * This runner only activates when the active Spring profile is NOT "prod".
 * In production, remove this class or annotate with @Profile("dev").
 *
 * To disable seeding entirely, comment out the @Bean below.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final CrimeReportRepository reportRepository;

    @Bean
    @Profile("!prod")   // does NOT run in production profile
    CommandLineRunner seedDatabase() {
        return args -> {
            if (reportRepository.count() > 0) {
                log.info("Database already seeded — skipping.");
                return;
            }

            log.info("Seeding demo data into H2 database…");

            List<CrimeReport> samples = List.of(
                buildReport("SC-2025-QX829", "Financial Fraud",        Severity.HIGH,     ReportStatus.ONGOING,
                    LocalDate.of(2025, 3, 12), "State Finance Ministry",
                    "Multiple officials were observed redirecting public procurement funds to shell companies. "
                    + "Invoices were inflated by 340% for road construction materials. Evidence includes photographs "
                    + "of forged tender documents and witness testimonies from three department clerks."),

                buildReport("SC-2025-LM901", "Safety Hazard",          Severity.MEDIUM,   ReportStatus.PENDING,
                    LocalDate.of(2025, 4, 1), "Industrial Zone, Sector 7",
                    "A chemical storage facility has been discharging untreated waste into the municipal water supply "
                    + "after business hours. Residents in surrounding areas have reported skin irritation and discoloured "
                    + "tap water since March 2025. No regulatory authority has responded to prior complaints."),

                buildReport("SC-2025-ZZ774", "Corruption",             Severity.CRITICAL, ReportStatus.PENDING,
                    LocalDate.of(2025, 2, 28), "District Court, Block C",
                    "A senior judicial clerk is allegedly selling case-schedule information to attorneys, "
                    + "allowing them to file injunctions that consistently delay opposing parties. "
                    + "Payments are made through intermediaries in cryptocurrency. "
                    + "I have records of three such transactions totalling approximately ₹12 lakhs."),

                buildReport("SC-2025-TX124", "Abuse of Power",         Severity.HIGH,     ReportStatus.ONGOING,
                    LocalDate.of(2025, 1, 15), "Municipal Corporation Office",
                    "The ward officer is extorting small business owners for building-plan approvals. "
                    + "Refusal results in inspections that result in arbitrary code violations. "
                    + "At least 14 businesses have been affected in the last 6 months."),

                buildReport("SC-2025-MN456", "Environmental Violation", Severity.MEDIUM,  ReportStatus.SOLVED,
                    LocalDate.of(2024, 11, 5), "Coastal Expressway Construction Site",
                    "Construction debris is being dumped into the mangrove reserve at night. "
                    + "GPS coordinates of three active dumping sites have been recorded. "
                    + "A drone survey conducted on 04-Nov-2024 captured clear footage."),

                buildReport("SC-2025-RK221", "Financial Fraud",        Severity.LOW,      ReportStatus.SOLVED,
                    LocalDate.of(2024, 12, 18), "District Education Board",
                    "Funds allocated for school computer labs were siphoned off. "
                    + "Lab equipment shown in audit photos is second-hand hardware purchased at new prices. "
                    + "Difference approximately ₹8.5 lakhs across 4 schools."),

                buildReport("SC-2025-BV993", "Corruption",             Severity.HIGH,     ReportStatus.PENDING,
                    LocalDate.of(2025, 3, 30), "Regional Passport Office",
                    "Passport agents are operating openly with staff inside the office. "
                    + "Applicants are being directed to agents who charge ₹8,000–₹15,000 for 'express processing'. "
                    + "I observed a staff member passing application files directly to an agent on 29-March-2025.")
            );

            reportRepository.saveAll(samples);
            log.info("✔ Seeded {} demo reports into the database.", samples.size());
            log.info("─────────────────────────────────────────────────────────");
            log.info("  Admin Login →  Employee ID : {}",  "EMP-10042");
            log.info("               Password     : {}",  "sovereign2025");
            log.info("  H2 Console  →  http://localhost:8080/h2-console");
            log.info("  JDBC URL    →  jdbc:h2:mem:sovereigndb");
            log.info("─────────────────────────────────────────────────────────");
        };
    }

    private CrimeReport buildReport(String token, String category, Severity severity,
                                     ReportStatus status, LocalDate date,
                                     String org, String description) {
        CrimeReport r = new CrimeReport();
        r.setTrackingToken(token);
        r.setCategory(category);
        r.setSeverity(severity);
        r.setStatus(status);
        r.setIncidentDate(date);
        r.setOrganization(org);
        r.setDescription(description);
        return r;
    }
}
