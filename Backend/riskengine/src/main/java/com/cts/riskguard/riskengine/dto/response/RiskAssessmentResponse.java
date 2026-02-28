package com.cts.riskguard.riskengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessmentResponse {
    private Long id;
    private Long applicationId;
    private Long customerId;
    private Integer riskScore;
    private String riskLevel;
    private Map<String, Object> riskComponents;
    private String assessmentType;
    private String result;
    private String reason;
    private LocalDateTime assessmentDate;
    private String assessedBy;
    private String status;
    private Map<String, Object> coverageLimits;
    private List<String> rulesApplied;
    private List<String> exclusions;
    private LocalDateTime createdAt;
}

