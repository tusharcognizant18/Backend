package com.cts.riskguard.auth.api;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Temporary endpoint to help diagnose auth/authorization issues.
 * Remove in production.
 */
@Profile("dev")
@RestController
@RequestMapping("/api/auth")
public class DebugController {

	@GetMapping("/whoami")
	public Object whoami(Authentication authentication, @AuthenticationPrincipal UserDetails principal) {
		// Prefer the injected Authentication if available, otherwise fall back to the SecurityContext
		Authentication auth = authentication != null ? authentication : SecurityContextHolder.getContext().getAuthentication();
		if (auth == null) {
			return "anonymous";
		}
		List<String> authorities = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
		String principalName = principal != null ? principal.getUsername() : (auth.getPrincipal() == null ? null : auth.getPrincipal().toString());
		return new Object() {
			public final String name = auth.getName();
			public final boolean authenticated = auth.isAuthenticated();
			public final String principal = principalName;
			public final List<String> roles = authorities;
		};
	}
}
