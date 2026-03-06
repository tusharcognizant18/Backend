package com.cts.application.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * Feign Client to call Product Service for product/coverage details.
 * Eureka name: PRODUCT-SERVICE
 */
@FeignClient(name = "PRODUCT-SERVICE")
public interface ProductServiceClient {

    @GetMapping("/api/products")
    List<Map<String, Object>> getAllProducts();

    @GetMapping("/api/products/{id}")
    Map<String, Object> getProductById(@PathVariable Long id);

    /**
     * Search products by type and coverage level.
     * Example: /api/products/search?productType=HEALTH&coverageLevel=BASIC
     */
    @GetMapping("/api/products/search")
    List<Map<String, Object>> searchProducts(
            @RequestParam(required = false) String productType,
            @RequestParam(required = false) String coverageLevel
    );
}

