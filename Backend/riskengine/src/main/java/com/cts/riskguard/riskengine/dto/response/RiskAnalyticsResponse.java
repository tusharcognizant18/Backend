package com.cts.riskguard.riskengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAnalyticsResponse {
    private Double averageRiskScore;
    private Map<String, Integer> riskDistribution;
    private Double approvalRate;
    private Double declineRate;
    private Double reviewRate;
}

