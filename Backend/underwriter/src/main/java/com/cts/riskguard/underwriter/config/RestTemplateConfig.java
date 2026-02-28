package com.cts.riskguard.underwriter.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for RestTemplate with Eureka service discovery.
 * The @LoadBalanced annotation enables client-side load balancing
 * and Eureka service discovery by service name.
 */
@Configuration
public class RestTemplateConfig {

    /**
     * Create a LoadBalanced RestTemplate bean.
     * This allows calling other services by their Eureka service name
     * instead of hardcoded URLs.
     *
     * Example:
     * restTemplate.getForObject("http://risk-service/api/check", String.class)
     */
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

