package com.cts.riskguard.auth.security;

import com.cts.riskguard.auth.user.RiskGuardUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * RiskGuard email-based users (User).
 * This is intentionally NOT a Spring @Service to avoid multiple UserDetailsService beans.
 * It gets used internally by CompositeUserDetailsService.
 */
@Service
public class RgUserDetailsService implements UserDetailsService {

	private final RiskGuardUserRepository users;

	public RgUserDetailsService(RiskGuardUserRepository users) {
		this.users = users;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		return users.findByEmail(email)
				.map(RgUserPrincipal::new)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}
}
