package com.cts.riskguard.customer.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Value("${security.dev-permit-all:false}")
	private boolean devPermitAll;

	@Value("${spring.security.oauth2.resourceserver.jwt.secret:}")
	private String jwtSecret;

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectProvider<JwtDecoder> jwtDecoderProvider) throws Exception {

		http
				// CORS is handled by the API Gateway — disable here to avoid duplicate headers
				.cors(AbstractHttpConfigurer::disable)
				.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		// DEV MODE: allow everything (no JWT needed) so you can test endpoints in Postman.
		if (devPermitAll) {
			http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
			return http.build();
		}

		http.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/customers/health").permitAll()
				.anyRequest().authenticated());

		JwtDecoder decoder = jwtDecoderProvider.getIfAvailable();
		if (decoder != null) {
			http.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(decoder)));
		}

		return http.build();
	}


	@Bean
	@ConditionalOnProperty(name = "spring.security.oauth2.resourceserver.jwt.secret")
	JwtDecoder jwtDecoder() {
		if (jwtSecret == null || jwtSecret.isBlank()) {
			throw new IllegalStateException(
					"JWT decoder not configured. Set spring.security.oauth2.resourceserver.jwt.secret (non-empty)");
		}
		SecretKeySpec secretKey = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		return NimbusJwtDecoder.withSecretKey(secretKey).build();
	}
}
