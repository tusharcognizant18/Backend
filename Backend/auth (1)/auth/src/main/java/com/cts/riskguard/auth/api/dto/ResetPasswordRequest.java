package com.cts.riskguard.auth.api.dto;

import jakarta.validation.constraints.*;

public record ResetPasswordRequest(
		@NotBlank @Email String email,
		@NotBlank String otp,
		@NotBlank @Size(min = 6, max = 72) String newPassword
) {
}

