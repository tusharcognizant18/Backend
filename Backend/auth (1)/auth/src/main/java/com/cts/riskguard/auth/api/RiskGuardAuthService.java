package com.cts.riskguard.auth.api;

import com.cts.riskguard.auth.api.dto.*;
import com.cts.riskguard.auth.mail.EmailService;
import com.cts.riskguard.auth.security.RgJwtService;
import com.cts.riskguard.auth.user.*;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class RiskGuardAuthService {

	private static final Logger log = LoggerFactory.getLogger(RiskGuardAuthService.class);
	private static final SecureRandom RANDOM = new SecureRandom();

	private final RiskGuardUserRepository users;
	private final OtpTokenRepository otpTokens;
	private final PasswordEncoder passwordEncoder;
	private final RgJwtService jwtService;
	private final EmailService emailService;

	public RiskGuardAuthService(RiskGuardUserRepository users,
							OtpTokenRepository otpTokens,
							PasswordEncoder passwordEncoder,
							RgJwtService jwtService,
							EmailService emailService) {
		this.users = users;
		this.otpTokens = otpTokens;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.emailService = emailService;
	}

	/**
	 * OTP-based registration:
	 * - Creates the user disabled
	 * - Generates 6-digit OTP
	 * - Sends OTP to the provided email
	 * - Stores ONLY a hashed OTP in otp_tokens
	 * - User becomes enabled after verify-otp, and then receives JWT
	 */
	@Transactional
	public AuthResponse register(RgRegisterRequest request) {
		if (users.existsByEmail(request.email())) {
			throw new IllegalArgumentException("Email already exists");
		}

		User user = User.builder()
				.name(request.name())
				.email(request.email())
				.password(passwordEncoder.encode(request.password()))
				.phone(request.phone())
				.role(request.role())
				.dob(request.dob())
				.department(request.department())
				.experience(request.experience())
				.isEnabled(Boolean.FALSE)
				.build();

		users.save(user);

		String rawOtp = issueOtpForUser(user, "Register");

		// No token yet until OTP is verified — OTP returned in response for UI display
		return new AuthResponse(null, user.getRole(), user.getName(), user.getId(), user.getEmail(), user.getPhone(), user.getDob(), rawOtp);
	}

	@Transactional
	public AuthResponse verifyOtp(VerifyOtpRequest request) {
		User user = users.findByEmail(request.email())
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		OtpToken token = otpTokens.findByUser(user)
				.orElseThrow(() -> new IllegalArgumentException("OTP not found. Please register or request forgot-password again."));

		if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
			otpTokens.delete(token);
			throw new BadCredentialsException("OTP expired");
		}

		if (!passwordEncoder.matches(request.otp(), token.getHashedOtp())) {
			throw new BadCredentialsException("Invalid OTP");
		}

		// Consume OTP token on success
		otpTokens.delete(token);

		user.setIsEnabled(Boolean.TRUE);
		users.save(user);

		String jwt = jwtService.generateToken(user);
		return new AuthResponse(jwt, user.getRole(), user.getName(), user.getId(), user.getEmail(), user.getPhone(), user.getDob(), null);
	}

	public AuthResponse login(RgLoginRequest request) {
		User user = users.findByEmail(request.email())
				.orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

		// Manually verify password — avoids Spring Security's filter chain
		// converting DisabledException/BadCredentialsException to 403 before controller handles it
		if (!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new BadCredentialsException("Invalid email or password");
		}

		if (!Boolean.TRUE.equals(user.getIsEnabled())) {
			throw new DisabledException("Account not verified. Please check your email for OTP.");
		}

		String jwt = jwtService.generateToken(user);
		return new AuthResponse(jwt, user.getRole(), user.getName(), user.getId(), user.getEmail(), user.getPhone(), user.getDob(), null);
	}

	/**
	 * OTP is also used for password reset.
	 */
	@Transactional
	public java.util.Map<String, String> forgotPassword(String email) {
		User user = users.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		String rawOtp = issueOtpForUser(user, "Forgot password");
		return java.util.Map.of("message", "OTP generated successfully.", "otp", rawOtp);
	}

	@Transactional
	public String resetPassword(ResetPasswordRequest request) {
		User user = users.findByEmail(request.email())
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		OtpToken token = otpTokens.findByUser(user)
				.orElseThrow(() -> new IllegalArgumentException("No OTP found. Please request forgot password."));

		if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
			otpTokens.delete(token);
			throw new BadCredentialsException("OTP expired");
		}
		if (!passwordEncoder.matches(request.otp(), token.getHashedOtp())) {
			throw new BadCredentialsException("Invalid OTP");
		}

		// Consume OTP token on success
		otpTokens.delete(token);

		user.setPassword(passwordEncoder.encode(request.newPassword()));
		users.save(user);
		return "Password reset successful";
	}

	@Transactional
	public String changePassword(ChangePasswordRequest request) {
		User user = users.findByEmail(request.email())
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
			throw new BadCredentialsException("Current password is incorrect");
		}

		user.setPassword(passwordEncoder.encode(request.newPassword()));
		users.save(user);
		return "Password changed successfully";
	}


	private String issueOtpForUser(User user, String reason) {
		// Ensure only one active OTP at a time
		otpTokens.deleteByUser(user);

		String rawOtp = generateOtp();
		String hashed = passwordEncoder.encode(rawOtp);

		OtpToken token = OtpToken.builder()
				.user(user)
				.hashedOtp(hashed)
				.expiryDate(LocalDateTime.now().plusMinutes(10))
				.build();
		otpTokens.save(token);

		log.info("{} OTP requested for {} => returning OTP in response (email disabled)", reason, user.getEmail());
		// Commented out: email sending disabled — OTP is returned directly in API response
		// emailService.sendOtp(user.getEmail(), rawOtp);

		return rawOtp;
	}

	private String generateOtp() {
		int value = 100000 + RANDOM.nextInt(900000);
		return String.valueOf(value);
	}

	@Transactional
	public String validateForgotPasswordOtp(VerifyOtpRequest request) {
		User user = users.findByEmail(request.email())
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		OtpToken token = otpTokens.findByUser(user)
				.orElseThrow(() -> new IllegalArgumentException("No OTP found. Please request forgot password."));

		if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
			otpTokens.delete(token);
			throw new BadCredentialsException("OTP expired");
		}

		if (!passwordEncoder.matches(request.otp(), token.getHashedOtp())) {
			throw new BadCredentialsException("Invalid OTP");
		}

		return "OTP valid";
	}
}
