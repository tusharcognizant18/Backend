package com.cts.riskguard.customer.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

/**
 * Feign Client to call Auth Service.
 * Used to fetch user identity data (name, email) which is stored in Auth's rg_users table.
 * Eureka name: AUTH (spring.application.name=auth → uppercased)
 */
@FeignClient(name = "AUTH")
public interface AuthServiceClient {

    @GetMapping("/auth/user/{id}")
    Map<String, Object> getUserById(@PathVariable Long id);

    @GetMapping("/auth/users")
    List<Map<String, Object>> getAllUsers();
}

