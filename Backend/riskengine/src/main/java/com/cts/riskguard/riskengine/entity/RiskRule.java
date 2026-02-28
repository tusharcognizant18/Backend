package com.cts.riskguard.riskengine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "risk_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_type", nullable = false)
    private String productType;

    @Column(name = "label")
    private String label;

    @Column(name = "score_min", nullable = false)
    private Integer scoreMin;

    @Column(name = "score_max", nullable = false)
    private Integer scoreMax;

    @Column(name = "decision", nullable = false)
    private String decision;

    @Column(name = "premium")
    private String premium;

    @Column(columnDefinition = "JSON")
    private String rules;

    @Column(name = "age_limit")
    private Integer ageLimit;

    @Column(name = "max_risk_score")
    private Integer maxRiskScore;

    @Column(name = "auto_approve_threshold")
    private Integer autoApproveThreshold;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

