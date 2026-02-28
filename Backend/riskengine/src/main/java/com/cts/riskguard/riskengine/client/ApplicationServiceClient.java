package com.cts.riskguard.riskengine.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Feign Client to call Application Service.
 * Used to fetch application details for risk assessment.
 * Eureka name: APPLICATION-SERVICE
 */
@FeignClient(name = "APPLICATION-SERVICE")
public interface ApplicationServiceClient {

    @GetMapping("/api/applications/{id}")
    Map<String, Object> getApplicationById(@PathVariable Long id);
}

