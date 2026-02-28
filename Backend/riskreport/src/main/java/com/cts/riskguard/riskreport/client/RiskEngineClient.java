package com.cts.riskguard.riskreport.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Feign Client to call Risk Engine Service.
 * Used to fetch risk assessment data for generating risk reports.
 * Eureka name: RISKENGINE-SERVICE
 */
@FeignClient(name = "RISKENGINE-SERVICE")
public interface RiskEngineClient {

    @GetMapping("/api/risk/assessments/application/{applicationId}")
    Map<String, Object> getRiskAssessmentByApplication(@PathVariable Long applicationId);

    @GetMapping("/api/risk/assessments/{id}")
    Map<String, Object> getRiskAssessmentById(@PathVariable Long id);
}

