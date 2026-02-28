package com.cts.riskguard.riskengine.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateRiskAssessmentRequest {
    private Long applicationId;
    private Long customerId;
    private String assessmentType;
    private Map<String, Object> applicationData;
}

