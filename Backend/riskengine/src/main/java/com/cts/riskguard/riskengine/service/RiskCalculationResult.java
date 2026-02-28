package com.cts.riskguard.riskengine.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskCalculationResult {
    private Integer riskScore;
    private String riskLevel;
    private Map<String, Object> riskComponents;
}

