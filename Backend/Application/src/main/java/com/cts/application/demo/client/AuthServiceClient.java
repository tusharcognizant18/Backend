package com.cts.application.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

/**
 * Feign Client to call Auth Service for user data.
 * Used to fetch customer name/email when creating applications.
 * Eureka name: AUTH
 */
@FeignClient(name = "AUTH")
public interface AuthServiceClient {

    @GetMapping("/auth/user/{id}")
    Map<String, Object> getUserById(@PathVariable Long id);

    @GetMapping("/auth/users")
    List<Map<String, Object>> getAllUsers();
}

