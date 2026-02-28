package com.cts.riskguard.riskengine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "risk_assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long applicationId;

    @Column(nullable = false)
    private Long customerId;

    @Column(name = "risk_score", nullable = false)
    private Integer riskScore;

    @Column(name = "risk_level")
    private String riskLevel;

    @Column(columnDefinition = "JSON")
    private String riskComponents;

    @Column(name = "assessment_type")
    private String assessmentType;

    @Column(columnDefinition = "JSON")
    private String coverageLimits;

    @Column(columnDefinition = "JSON")
    private String rulesApplied;

    @Column(columnDefinition = "JSON")
    private String exclusions;

    @Column(name = "result")
    private String result;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "assessment_date")
    private LocalDateTime assessmentDate;

    @Column(name = "assessed_by")
    private String assessedBy;

    @Column(name = "status")
    private String status;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (assessmentDate == null) {
            assessmentDate = LocalDateTime.now();
        }
        if (assessedBy == null) {
            assessedBy = "AUTOMATED_SYSTEM";
        }
        if (status == null) {
            status = "COMPLETED";
        }
    }
}

