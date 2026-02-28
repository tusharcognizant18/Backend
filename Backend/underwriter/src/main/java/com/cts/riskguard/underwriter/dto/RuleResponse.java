package com.cts.riskguard.underwriter.dto;

import com.cts.riskguard.underwriter.entity.enums.DecisionEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for returning underwriter rule information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleResponse {

    private Long id;
    private Long underwriterId;
    private String label;
    private String productType;
    private Integer scoreMin;
    private Integer scoreMax;
    private DecisionEnum decision;
    private String premium;
    private List<String> rules;
    private Integer ageLimit;
    private Integer maxRiskScore;
    private Integer autoApproveThreshold;
    private LocalDateTime createdAt;
}

