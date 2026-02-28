package com.cts.riskguard.customer.security;

import java.io.IOException;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Validates JWT from "Authorization: Bearer <token>" header.
 *
 * Note: Spring Boot Resource Server already provides a built-in Bearer token filter.
 * This custom filter is included to match the requirement and to allow custom claim handling.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnBean(JwtDecoder.class)
@ConditionalOnProperty(name = "security.custom-jwt-filter.enabled", havingValue = "true")
public class JwtRequestFilter extends OncePerRequestFilter {

	private final JwtDecoder jwtDecoder;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");
		if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
			String tokenValue = authHeader.substring(7);
			try {
				Jwt jwt = jwtDecoder.decode(tokenValue);
				JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
				SecurityContextHolder.getContext().setAuthentication(authentication);
			} catch (Exception ex) {
				SecurityContextHolder.clearContext();
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				return;
			}
		}

		filterChain.doFilter(request, response);
	}
}
