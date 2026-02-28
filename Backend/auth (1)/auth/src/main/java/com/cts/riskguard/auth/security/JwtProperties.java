package com.cts.riskguard.auth.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "auth.jwt")
public record JwtProperties(
		String secret,
		Duration accessTokenTtl,
		Duration refreshTokenTtl
) {
	public JwtProperties {
		// Provide sensible defaults if not configured.
		if (accessTokenTtl == null) {
			accessTokenTtl = Duration.ofHours(24);
		}
		if (refreshTokenTtl == null) {
			refreshTokenTtl = Duration.ofDays(7);
		}
	}
}
