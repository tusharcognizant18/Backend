package com.cts.riskguard.riskreport.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

/**
 * Disabled: this initializer seeds the old full RiskReport schema.
 * You’re now using the minimal db.json schema (risk_report table) instead.
 */
@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    // intentionally empty
}
