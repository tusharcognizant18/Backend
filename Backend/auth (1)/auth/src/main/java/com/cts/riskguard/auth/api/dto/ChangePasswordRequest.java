package com.cts.riskguard.auth.api.dto;

import jakarta.validation.constraints.*;

public record ChangePasswordRequest(
		@NotBlank @Email String email,
		@NotBlank String currentPassword,
		@NotBlank @Size(min = 6, max = 72) String newPassword
) {
}

