package com.cts.riskguard.auth.bootstrap;

import com.cts.riskguard.auth.user.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner seedUsers(RiskGuardUserRepository users, PasswordEncoder encoder) {
		return args -> {
			seed(users, encoder,
					"admin@riskguard.com",
					"Admin",
					"Admin@123",
					RiskGuardRole.ADMIN,
					true);

			seed(users, encoder,
					"underwriter@riskguard.com",
					"Underwriter",
					"Underwriter@123",
					RiskGuardRole.UNDERWRITER,
					true);
		};
	}

	private void seed(RiskGuardUserRepository users,
				  PasswordEncoder encoder,
				  String email,
				  String name,
				  String password,
				  RiskGuardRole role,
				  boolean enabled) {
		var existing = users.findByEmail(email);
		if (existing.isPresent()) {
			// Ensure existing seed users are enabled and have correct password
			var user = existing.get();
			if (!Boolean.TRUE.equals(user.getIsEnabled())) {
				user.setIsEnabled(true);
				user.setPassword(encoder.encode(password));
				users.save(user);
			}
			return;
		}
		User user = User.builder()
				.name(name)
				.email(email)
				.password(encoder.encode(password))
				.role(role)
				.isEnabled(enabled)
				.build();
		users.save(user);
	}
}

