package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for returning underwriter preference information.
 * Controls risk assessment display, decision templates, and case assignment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenceResponse {

    private Long id;
    private Long underwriterId;

    // Auto-approve threshold
    private Integer autoApproveThreshold;

    // Risk Assessment Level: basic, standard, comprehensive, expert
    private String riskAssessmentLevel;

    // Decision Template: standard, detailed, brief, custom
    private String decisionTemplates;

    // Case Assignment Method: round-robin, skill-based, workload-balanced
    private String caseAssignmentMethod;
}

