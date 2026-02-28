package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for application review requests.
 * Matches frontend db.json structure exactly.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationReviewRequest {

    @NotNull(message = "Decision is required")
    private String decision;

    private String reason;

    private Double premiumAdjustment;
}

