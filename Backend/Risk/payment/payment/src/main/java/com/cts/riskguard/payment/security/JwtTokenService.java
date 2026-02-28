package com.cts.riskguard.payment.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class JwtTokenService {

    private final SecretKey key;

    public JwtTokenService(@Value("${app.security.jwt.secret:}") String secret) {
        if (secret == null || secret.isBlank()) {
            // Keep the bean constructible even if security is disabled, but fail fast when used.
            this.key = null;
        } else {
            this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        }
    }

    public Claims parseAndValidate(String token) {
        if (key == null) {
            throw new IllegalStateException("app.security.jwt.secret must be configured when security is enabled");
        }
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}

