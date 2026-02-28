package com.cts.riskguard.customer.security;

// Dev JWT support has been intentionally disabled.
// Your project’s auth/login is handled by a separate Auth Service.
// Keeping this class as an empty config avoids startup failures due to missing secrets.

import org.springframework.context.annotation.Configuration;

@Configuration
public class DevJwtConfig {
    // Intentionally empty.
}
