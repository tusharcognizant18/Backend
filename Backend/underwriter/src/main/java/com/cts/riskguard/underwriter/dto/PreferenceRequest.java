package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating/updating underwriter preferences.
 * Controls risk assessment display, decision templates, and case assignment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreferenceRequest {

    // Auto-approve threshold - applications with risk score <= this are eligible for auto-approval
    private Integer autoApproveThreshold;

    // Risk Assessment Level: basic, standard, comprehensive, expert
    private String riskAssessmentLevel;

    // Decision Template: standard, detailed, brief, custom
    private String decisionTemplates;

    // Case Assignment Method: round-robin, skill-based, workload-balanced
    private String caseAssignmentMethod;
}

