package com.cts.riskguard.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	// CORS is handled by the API Gateway — do NOT add CORS headers here
	// to avoid duplicate Access-Control-Allow-Origin headers.

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
									  RgJwtAuthenticationFilter rgJwtFilter) throws Exception {
		http
				.cors(AbstractHttpConfigurer::disable)
				.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/error").permitAll()
						// Public auth endpoints
						.requestMatchers(HttpMethod.POST,
								"/auth/register",
								"/auth/verify-otp",
								"/auth/login",
								"/auth/forgot-password",
								"/auth/forgot-password/validate-otp",
								"/auth/reset-password",
								"/auth/change-password"
						).permitAll()
						// /me should require a valid Bearer token
						.requestMatchers(HttpMethod.GET, "/auth/me").authenticated()
						// Admin user management endpoint
						.requestMatchers(HttpMethod.GET, "/auth/users").permitAll()
						// Single user lookup for Feign clients
						.requestMatchers(HttpMethod.GET, "/auth/user/**").permitAll()
						// dev-only debug endpoints (controller itself is @Profile("dev"))
						.requestMatchers("/api/auth/**").permitAll()
						// keep existing endpoints working
						.requestMatchers("/actuator/**").permitAll()
						.anyRequest().authenticated()
				)
				.addFilterBefore(rgJwtFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
