package com.cts.riskguard.underwriter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.cts.riskguard.underwriter.entity.enums.DecisionEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for creating/updating underwriter rules.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RuleRequest {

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
}
