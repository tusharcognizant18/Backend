package com.cts.application.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * Feign Client to call Risk Engine Service for risk assessments.
 * Eureka name: RISKENGINE-SERVICE
 */
@FeignClient(name = "RISKENGINE-SERVICE")
public interface RiskEngineClient {

    @PostMapping("/api/risk/assessments")
    Map<String, Object> createRiskAssessment(@RequestBody Map<String, Object> data);

    @GetMapping("/api/risk/assessments/application/{applicationId}")
    Map<String, Object> getRiskAssessmentByApplication(@PathVariable Long applicationId);
}

