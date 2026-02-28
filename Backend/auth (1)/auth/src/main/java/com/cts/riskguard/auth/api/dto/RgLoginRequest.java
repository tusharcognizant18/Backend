package com.cts.riskguard.auth.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RgLoginRequest(
		@NotBlank @Email String email,
		@NotBlank String password
) {
}

