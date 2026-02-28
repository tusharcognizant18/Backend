package com.cts.riskguard.auth.api.dto;

import com.cts.riskguard.auth.user.RiskGuardRole;

import java.time.LocalDate;

public record AuthResponse(
		String token,
		RiskGuardRole role,
		String name,
		Long id,
		String email,
		String phone,
		LocalDate dob,
		String otp
) {
}

