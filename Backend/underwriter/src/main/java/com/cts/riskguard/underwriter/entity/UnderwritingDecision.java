package com.cts.riskguard.underwriter.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.cts.riskguard.underwriter.entity.enums.DecisionEnum;
import java.time.LocalDateTime;

/**
 * Entity representing an underwriting decision on an application.
 */
@Entity
@Table(name = "underwriting_decisions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnderwritingDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long applicationId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long underwriterId;

    @Column
    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DecisionEnum decision;

    @Column(length = 500)
    private String reason;

    @Column
    private Double premiumAdjustment;

    @Column(nullable = false, updatable = false)
    private LocalDateTime decisionDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (decisionDate == null) {
            decisionDate = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

