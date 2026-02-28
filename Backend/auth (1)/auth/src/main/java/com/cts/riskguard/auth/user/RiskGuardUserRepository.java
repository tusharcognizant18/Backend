package com.cts.riskguard.auth.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RiskGuardUserRepository extends JpaRepository<User, Long> {
	Optional<User> findByEmail(String email);
	boolean existsByEmail(String email);
}

