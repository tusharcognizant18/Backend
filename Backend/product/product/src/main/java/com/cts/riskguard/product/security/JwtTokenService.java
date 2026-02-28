package com.cts.riskguard.product.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class JwtTokenService {

	private static final Base64.Decoder B64URL = Base64.getUrlDecoder();
	private static final Base64.Encoder B64URL_NO_PAD = Base64.getUrlEncoder().withoutPadding();

	private final byte[] secret;
	private final ObjectMapper objectMapper;

	public JwtTokenService(
			@Value("${app.security.jwt.secret}") String secret,
			ObjectMapper objectMapper) {
		this.secret = secret.getBytes(StandardCharsets.UTF_8);
		this.objectMapper = objectMapper;
	}

	public JwtClaims parseAndValidate(String token) {
		String[] parts = token.split("\\.");
		if (parts.length != 3) {
			throw new IllegalArgumentException("Invalid JWT format");
		}

		String headerJson = new String(B64URL.decode(parts[0]), StandardCharsets.UTF_8);
		Map<String, Object> header = readJson(headerJson);

		String alg = String.valueOf(header.getOrDefault("alg", ""));
		if (!"HS256".equals(alg)) {
			throw new IllegalArgumentException("Unsupported JWT alg: " + alg);
		}

		String payloadJson = new String(B64URL.decode(parts[1]), StandardCharsets.UTF_8);
		Map<String, Object> payload = readJson(payloadJson);

		// exp validation if present
		Object expObj = payload.get("exp");
		if (expObj != null) {
			long exp = asLong(expObj);
			long now = Instant.now().getEpochSecond();
			if (now >= exp) {
				throw new IllegalArgumentException("JWT expired");
			}
		}

		// signature validation
		String signingInput = parts[0] + "." + parts[1];
		byte[] expectedSig = hmacSha256(signingInput.getBytes(StandardCharsets.UTF_8), secret);
		normalizedConstantTimeEquals(parts[2], B64URL_NO_PAD.encodeToString(expectedSig));

		return new JwtClaims(payload);
	}

	public String extractUsername(JwtClaims claims) {
		Object sub = claims.claims().get("sub");
		return sub != null ? String.valueOf(sub) : "unknown";
	}

	public List<String> extractRoles(JwtClaims claims) {
		Object roles = claims.claims().get("roles");
		if (roles instanceof List<?> list) {
			return list.stream().map(String::valueOf).toList();
		}
		Object role = claims.claims().get("role");
		if (role != null) {
			return Collections.singletonList(String.valueOf(role));
		}
		return List.of();
	}

	public record JwtClaims(Map<String, Object> claims) {
	}

	private Map<String, Object> readJson(String json) {
		try {
			return objectMapper.readValue(json, new TypeReference<>() {
			});
		} catch (Exception e) {
			throw new IllegalArgumentException("Invalid JWT JSON", e);
		}
	}

	private static long asLong(Object value) {
		if (value instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(value));
	}

	private static byte[] hmacSha256(byte[] data, byte[] secret) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret, "HmacSHA256"));
			return mac.doFinal(data);
		} catch (Exception e) {
			throw new IllegalStateException("Unable to compute HMAC", e);
		}
	}

	private static void normalizedConstantTimeEquals(String jwtSig, String expectedSig) {
		// Both are base64url without padding by JWT spec.
		byte[] a = jwtSig.getBytes(StandardCharsets.US_ASCII);
		byte[] b = expectedSig.getBytes(StandardCharsets.US_ASCII);
		if (!MessageDigest.isEqual(a, b)) {
			throw new IllegalArgumentException("Invalid JWT signature");
		}
	}
}
