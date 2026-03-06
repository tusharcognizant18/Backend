package com.cts.riskguard.riskengine.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

/**
 * Feign Client to call Underwriter Service.
 * Used to fetch underwriter rules for risk assessment.
 * This ensures SINGLE SOURCE OF TRUTH - all services use the same underwriter_rules table.
 * Eureka name: underwriter-service (port 8008)
 */
@FeignClient(name = "underwriter-service")
public interface UnderwriterServiceClient {

    /**
     * Get all underwriter rules from the underwriter_rules table.
     * These rules are managed by underwriters through the frontend Settings page.
     * @return List of rule objects with fields: id, label, productType, scoreMin, scoreMax, decision, premium, etc.
     */
    @GetMapping("/api/underwriter-rules")
    List<Map<String, Object>> getAllRules();
}


