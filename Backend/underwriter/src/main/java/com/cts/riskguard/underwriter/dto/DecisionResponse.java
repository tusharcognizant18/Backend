package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO for returning underwriting decision information.
 * Matches frontend db.json structure exactly.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DecisionResponse {

    private Long id;
    private Long applicationId;
    private Long underwriterId;
    private String decision;
    private String reason;
    private Double premiumAdjustment;
    private LocalDateTime createdAt;
}

