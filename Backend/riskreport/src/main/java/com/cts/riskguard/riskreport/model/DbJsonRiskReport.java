package com.cts.riskguard.riskreport.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Minimal table for the user's db.json requirement.
 *
 * IMPORTANT: This is intentionally mapped to a different table than the full
 * RiskReport entity to avoid Hibernate duplicate column mapping conflicts.
 */
@Entity
@Table(name = "risk_reports_min")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DbJsonRiskReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** db.json: reportID */
    @Column(name = "report_id", nullable = false)
    private String reportId;

    /** db.json: generatedDate */
    @Column(name = "generated_date", nullable = false)
    private LocalDateTime generatedDate;

    @Column(name = "average_risk_score")
    private Double averageRiskScore;

    @Column(name = "approval_rate")
    private Integer approvalRate;
}
