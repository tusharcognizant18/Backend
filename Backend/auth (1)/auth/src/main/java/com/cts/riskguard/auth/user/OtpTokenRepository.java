package com.cts.riskguard.auth.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
	Optional<OtpToken> findByUser(User user);
	long deleteByUser(User user);
}

