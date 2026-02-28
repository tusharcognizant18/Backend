package com.cts.application.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * Feign Client to call Policy Service for policy creation after application approval.
 * Eureka name: POLICY-SERVICE
 */
@FeignClient(name = "POLICY-SERVICE")
public interface PolicyServiceClient {

    @PostMapping("/api/policies")
    Map<String, Object> createPolicy(@RequestBody Map<String, Object> policyData);
}

