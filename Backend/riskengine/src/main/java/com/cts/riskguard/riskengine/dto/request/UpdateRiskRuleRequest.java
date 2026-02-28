package com.cts.riskguard.riskengine.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateRiskRuleRequest {
    private Integer scoreMin;
    private Integer scoreMax;
    private String decision;
    private String premium;
    private Integer ageLimit;
    private Integer maxRiskScore;
    private Integer autoApproveThreshold;
    private String label;
    private List<String> rules;
}

