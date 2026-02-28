package com.cts.riskguard.auth.api.dto;

import com.cts.riskguard.auth.user.RiskGuardRole;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record RgRegisterRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotBlank @Size(min = 6, max = 72) String password,
		String phone,
		@NotNull RiskGuardRole role,
		LocalDate dob,
		String department,
		Integer experience
) {
}

