package com.cts.riskguard.auth.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class RgJwtAuthenticationFilter extends OncePerRequestFilter {

	private final RgJwtService jwtService;

	public RgJwtAuthenticationFilter(RgJwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (auth == null || !auth.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String token = auth.substring("Bearer ".length()).trim();
		try {
			Claims claims = jwtService.parseAndValidate(token);
			String email = claims.get("email", String.class);
			String role = claims.get("role", String.class);
			if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
				simpleAuth(request, email, role);
			}
		} catch (Exception ignored) {
			// invalid token -> continue unauthenticated
		}

		filterChain.doFilter(request, response);
	}

	private void simpleAuth(HttpServletRequest request, String email, String role) {
		var authorities = role == null ? List.<SimpleGrantedAuthority>of() : List.of(new SimpleGrantedAuthority("ROLE_" + role));
		UsernamePasswordAuthenticationToken authentication =
				new UsernamePasswordAuthenticationToken(email, null, authorities);
		authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
		SecurityContextHolder.getContext().setAuthentication(authentication);
	}
}

