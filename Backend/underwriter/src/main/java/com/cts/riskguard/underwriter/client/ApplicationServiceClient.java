package com.cts.riskguard.underwriter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * Feign Client to call Application Service.
 * Used by underwriter to fetch and update application details.
 * Eureka name: APPLICATION-SERVICE
 */
@FeignClient(name = "APPLICATION-SERVICE")
public interface ApplicationServiceClient {

    @GetMapping("/api/applications/{id}")
    Map<String, Object> getApplicationById(@PathVariable Long id);

    @PatchMapping("/api/applications/{id}")
    Map<String, Object> updateApplicationStatus(@PathVariable Long id, @RequestBody Map<String, Object> data);
}

