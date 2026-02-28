package com.cts.riskguard.underwriter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign Client for Risk Engine Service
 * Service name: risk-service (registered with Eureka)
 * Actual URL: http://localhost:8004 (resolved by Eureka automatically)
 *
 * This interface allows calling RiskEngine endpoints without hardcoding the URL.
 * Eureka will resolve "risk-service" to the actual service location.
 */
@FeignClient(name = "RISKENGINE-SERVICE")
public interface RiskEngineClient {

    /**
     * Get risk assessment for an application
     * Maps to: GET /api/risk/assessments/application/{applicationId}
     */
    @GetMapping("/api/risk/assessments/application/{applicationId}")
    Object getRiskAssessment(@PathVariable Long applicationId);

    /**
     * Get risk assessment by ID
     * Maps to: GET /api/risk/assessments/{id}
     */
    @GetMapping("/api/risk/assessments/{id}")
    Object getAssessmentById(@PathVariable Long id);
}

