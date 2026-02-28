package com.cts.riskguard.underwriter.controller;

import com.cts.riskguard.underwriter.client.RiskEngineClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for Eureka Service Discovery demonstration
 * Shows how Underwriter service calls RiskEngine service using Feign Client
 */
@RestController
@RequestMapping("/api/underwriter")
public class EurekaServiceTestController {

    @Autowired
    private RiskEngineClient riskEngineClient;

    /**
     * Health check endpoint
     * URL: GET http://localhost:8008/api/underwriter/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "underwriter-service");
        response.put("status", "UP");
        response.put("port", 8008);
        return ResponseEntity.ok(response);
    }

    /**
     * Check if RiskEngine service is available via Eureka
     * This demonstrates service-to-service communication
     * URL: GET http://localhost:8008/api/underwriter/check-risk-engine
     */
    @GetMapping("/check-risk-engine")
    public ResponseEntity<?> checkRiskEngineHealth() {
        try {
            // This calls RiskEngine service using Feign Client
            // Feign automatically resolves "risk-service" using Eureka
            Object response = riskEngineClient.getRiskAssessment(1L);

            Map<String, Object> result = new HashMap<>();
            result.put("underwriterService", "underwriter-service");
            result.put("riskEngineStatus", "UP");
            result.put("riskEngineResponse", response);
            result.put("discoveryMethod", "Eureka Service Discovery");
            result.put("message", "Successfully called risk-service via Feign Client");

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("service", "underwriter-service");
            error.put("riskEngineStatus", "DOWN");
            error.put("error", "Failed to call risk-service");
            error.put("errorMessage", e.getMessage());

            return ResponseEntity.status(503).body(error);
        }
    }

    /**
     * Get service discovery information
     * Shows what services are discovered via Eureka
     * URL: GET http://localhost:8008/api/underwriter/service-info
     */
    @GetMapping("/service-info")
    public ResponseEntity<?> getServiceInfo() {
        Map<String, Object> info = new HashMap<>();

        info.put("currentService", "underwriter-service");
        info.put("currentPort", 8008);
        info.put("eurekaRegistry", "http://localhost:8761/eureka/");
        info.put("discoveredServices", new String[]{"risk-service (port 8004)"});

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("Health Check", "GET /api/underwriter/health");
        endpoints.put("Check RiskEngine", "GET /api/underwriter/check-risk-engine");
        endpoints.put("Service Info", "GET /api/underwriter/service-info");

        info.put("availableEndpoints", endpoints);

        return ResponseEntity.ok(info);
    }

    /**
     * Call RiskEngine to get assessment
     * Demonstrates service-to-service communication with path variable
     * URL: GET http://localhost:8008/api/underwriter/risk-assessment/1
     */
    @GetMapping("/risk-assessment/{applicationId}")
    public ResponseEntity<?> getRiskAssessment(@PathVariable Long applicationId) {
        try {
            Object riskData = riskEngineClient.getRiskAssessment(applicationId);

            Map<String, Object> response = new HashMap<>();
            response.put("applicationId", applicationId);
            response.put("riskData", riskData);
            response.put("source", "Called risk-service via Feign Client");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(503)
                .body("Error calling risk-service: " + e.getMessage());
        }
    }
}

