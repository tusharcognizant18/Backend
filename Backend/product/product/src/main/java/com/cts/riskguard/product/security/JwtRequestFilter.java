package com.cts.riskguard.product.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {

	private final JwtTokenService jwtTokenService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String token = authHeader.substring(7);
		try {
			JwtTokenService.JwtClaims claims = jwtTokenService.parseAndValidate(token);

			String username = jwtTokenService.extractUsername(claims);
			List<String> roles = jwtTokenService.extractRoles(claims);

			var authorities = roles.stream()
					.map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
					.map(SimpleGrantedAuthority::new)
					.toList();

			var authentication = new UsernamePasswordAuthenticationToken(username, null, authorities);
			authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
			SecurityContextHolder.getContext().setAuthentication(authentication);
		} catch (Exception ex) {
			// Invalid token -> clear context and continue. EntryPoint will handle 401 when needed.
			SecurityContextHolder.clearContext();
		}

		filterChain.doFilter(request, response);
	}
}
