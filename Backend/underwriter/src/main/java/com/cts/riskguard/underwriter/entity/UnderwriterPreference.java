package com.cts.riskguard.underwriter.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entity representing underwriter-specific preferences and settings.
 * Controls how risk assessment is displayed and how cases are assigned.
 */
@Entity
@Table(name = "underwriter_preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnderwriterPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long underwriterId;

    // Auto-approve threshold - applications with risk score <= this are eligible for auto-approval
    @Column
    private Integer autoApproveThreshold = 30;

    // Risk Assessment Level: basic, standard, comprehensive, expert
    // Controls how detailed the risk analysis is displayed
    @Column
    private String riskAssessmentLevel = "comprehensive";

    // Decision Template: standard, detailed, brief, custom
    // Controls the format of decision messages
    @Column
    private String decisionTemplates = "standard";

    // Case Assignment Method: round-robin, skill-based, workload-balanced
    // Controls how applications are assigned to underwriters
    @Column
    private String caseAssignmentMethod = "round-robin";

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (autoApproveThreshold == null) {
            autoApproveThreshold = 30;
        }
        if (riskAssessmentLevel == null) {
            riskAssessmentLevel = "comprehensive";
        }
        if (decisionTemplates == null) {
            decisionTemplates = "standard";
        }
        if (caseAssignmentMethod == null) {
            caseAssignmentMethod = "round-robin";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

