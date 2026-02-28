package com.cts.riskguard.auth.api.dto;

import java.util.Set;

public record MeResponse(
		String username,
		Set<String> roles
) {
}

