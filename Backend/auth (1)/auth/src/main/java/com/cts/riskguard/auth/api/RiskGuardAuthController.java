package com.cts.riskguard.auth.api;

import com.cts.riskguard.auth.api.dto.*;
import com.cts.riskguard.auth.user.RiskGuardUserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/auth")
public class RiskGuardAuthController {

	private final RiskGuardAuthService authService;
    private final RiskGuardUserRepository users;


	public RiskGuardAuthController(RiskGuardAuthService authService,RiskGuardUserRepository users) {
		this.authService = authService;
        this.users = users;
	}

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RgRegisterRequest request) {
		return ResponseEntity.ok(authService.register(request));
	}

	@PostMapping("/verify-otp")
	public ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
		return ResponseEntity.ok(authService.verifyOtp(request));
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody RgLoginRequest request) {
		try {
			return ResponseEntity.ok(authService.login(request));
		} catch (DisabledException e) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN)
					.body(Map.of("error", e.getMessage()));
		} catch (BadCredentialsException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("error", "Invalid email or password"));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("error", "Login failed. Please try again."));
		}
	}

	public record ForgotPasswordRequest(@NotBlank @Email String email) {}

	@PostMapping("/forgot-password")
	public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
		return ResponseEntity.ok(authService.forgotPassword(request.email()));
	}

	@PostMapping("/reset-password")
	public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
		return ResponseEntity.ok(authService.resetPassword(request));
	}

	@PostMapping("/change-password")
	public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
		try {
			return ResponseEntity.ok(Map.of("message", authService.changePassword(request)));
		} catch (BadCredentialsException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("error", e.getMessage()));
		}
	}

    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(Authentication authentication) {
        String email = authentication.getName();

        MeResponse response = users.findByEmail(email)
                .map(u -> new MeResponse(
                        u.getName(),
                        Set.of(u.getRole().name())
                ))
                .orElseGet(() -> new MeResponse(email, Set.of()));

        return ResponseEntity.ok(response);
    }

    /**
     * Get a single user by ID — used by Feign clients from other services.
     */
    @GetMapping("/user/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        return users.findById(id)
                .map(u -> {
                    Map<String, Object> map = new java.util.LinkedHashMap<>();
                    map.put("id", u.getId());
                    map.put("name", u.getName());
                    map.put("email", u.getEmail());
                    map.put("phone", u.getPhone());
                    map.put("role", u.getRole().name());
                    map.put("dob", u.getDob());
                    map.put("createdAt", u.getCreatedAt());
                    return map;
                })
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * List all users — used by Admin portal for User Management.
     * Returns id, name, email, phone, role, dob, createdAt for each user.
     */
    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        List<Map<String, Object>> userList = users.findAll().stream()
                .map(u -> {
                    Map<String, Object> map = new java.util.LinkedHashMap<>();
                    map.put("id", u.getId());
                    map.put("name", u.getName());
                    map.put("email", u.getEmail());
                    map.put("phone", u.getPhone());
                    map.put("role", u.getRole().name());
                    map.put("dob", u.getDob());
                    map.put("createdAt", u.getCreatedAt());
                    map.put("isEnabled", u.getIsEnabled());
                    return map;
                })
                .toList();
        return ResponseEntity.ok(userList);
    }

	@PostMapping("/forgot-password/validate-otp")
	public ResponseEntity<Map<String, String>> validateForgotPasswordOtp(@Valid @RequestBody VerifyOtpRequest request) {
		return ResponseEntity.ok(Map.of("message", authService.validateForgotPasswordOtp(request)));
	}
}
