package com.cts.riskguard.auth.security;

import com.cts.riskguard.auth.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class RgJwtService {

	private final JwtProperties properties;
	private final SecretKey key;

	public RgJwtService(JwtProperties properties) {
		this.properties = properties;
		byte[] bytes = properties.secret() == null ? new byte[0] : properties.secret().getBytes(StandardCharsets.UTF_8);
		if (bytes.length < 32) {
			throw new IllegalArgumentException("auth.jwt.secret must be at least 32 characters");
		}
		this.key = Keys.hmacShaKeyFor(bytes);
	}

	public String generateToken(User user) {
		Instant now = Instant.now();
		Instant exp = now.plus(24, ChronoUnit.HOURS);
		return Jwts.builder()
				.subject(user.getEmail())
				.issuedAt(Date.from(now))
				.expiration(Date.from(exp))
				.claim("userId", user.getId())
				.claim("role", user.getRole().name())
				.claim("email", user.getEmail())
				.signWith(key)
				.compact();
	}

	public Claims parseAndValidate(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
}

