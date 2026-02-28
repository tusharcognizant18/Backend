package com.cts.riskguard.riskengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskRuleResponse {
    private Long id;
    private String productType;
    private String label;
    private Integer scoreMin;
    private Integer scoreMax;
    private String decision;
    private String premium;
    private Integer ageLimit;
    private Integer maxRiskScore;
    private Integer autoApproveThreshold;
    private List<String> rules;
    private LocalDateTime createdAt;
}

