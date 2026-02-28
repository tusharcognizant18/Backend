package com.cts.riskguard.underwriter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating/updating underwriting decisions.
 * Accepts both backend field names (decision, reason) and
 * frontend field names (status, decisionReason).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DecisionRequest {

    private Long applicationId;

    private Long customerId;

    /** Backend field name */
    private String decision;

    /** Frontend sends "status" instead of "decision" */
    private String status;

    /** Backend field name */
    private String reason;

    /** Frontend sends "decisionReason" instead of "reason" */
    private String decisionReason;

    private Double premiumAdjustment;

    private String assessmentId;

    private Integer riskScore;

    /**
     * Resolve decision: prefer "decision", fallback to "status"
     */
    public String getResolvedDecision() {
        if (decision != null && !decision.isBlank()) return decision;
        if (status != null && !status.isBlank()) return status;
        return null;
    }

    /**
     * Resolve reason: prefer "reason", fallback to "decisionReason"
     */
    public String getResolvedReason() {
        if (reason != null && !reason.isBlank()) return reason;
        if (decisionReason != null && !decisionReason.isBlank()) return decisionReason;
        return null;
    }
}

