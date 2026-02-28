package com.cts.riskguard.underwriter.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.cts.riskguard.underwriter.entity.enums.DecisionEnum;
import java.time.LocalDateTime;

/**
 * Entity representing pre-defined underwriting rules for an underwriter.
 */
@Entity
@Table(name = "underwriter_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnderwriterRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long underwriterId;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private String productType;

    @Column(nullable = false)
    private Integer scoreMin;

    @Column(nullable = false)
    private Integer scoreMax;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DecisionEnum decision;

    @Column(nullable = false)
    private String premium;

    @Column(columnDefinition = "TEXT")
    private String rules;

    @Column
    private Integer ageLimit;

    @Column
    private Integer maxRiskScore;

    @Column
    private Integer autoApproveThreshold;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

