package com.cts.riskguard.underwriter.controller;

import com.cts.riskguard.underwriter.security.JwtUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Token Generation Controller - For Development Only
 * When external auth service is ready, disable this controller
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Generate JWT token - POST method
     * POST /api/auth/generate-token
     * Body: {"userId": 1, "role": "UNDERWRITER"}
     */
    @PostMapping("/generate-token")
    public ResponseEntity<TokenResponse> generateToken(@RequestBody TokenRequest request) {
        if (request.getUserId() == null) {
            request.setUserId(1L);
        }
        if (request.getRole() == null || request.getRole().isEmpty()) {
            request.setRole("UNDERWRITER");
        }

        String token = jwtUtil.generateToken(request.getUserId(), request.getRole());

        TokenResponse response = new TokenResponse();
        response.setToken(token);
        response.setUserId(request.getUserId());
        response.setRole(request.getRole());
        response.setExpiresIn(86400000L);
        response.setTokenType("Bearer");

        return ResponseEntity.ok(response);
    }

    /**
     * Generate JWT token - GET method (quick access)
     * GET /api/auth/token?userId=1&role=UNDERWRITER
     */
    @GetMapping("/token")
    public ResponseEntity<TokenResponse> getToken(
            @RequestParam(required = false, defaultValue = "1") Long userId,
            @RequestParam(required = false, defaultValue = "UNDERWRITER") String role) {

        String token = jwtUtil.generateToken(userId, role);

        TokenResponse response = new TokenResponse();
        response.setToken(token);
        response.setUserId(userId);
        response.setRole(role);
        response.setExpiresIn(86400000L);
        response.setTokenType("Bearer");

        return ResponseEntity.ok(response);
    }

    /**
     * Validate token
     * POST /api/auth/validate-token
     * Body: {"token": "your-jwt-token"}
     */
    @PostMapping("/validate-token")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestBody Map<String, String> request) {
        String token = request.get("token");

        Map<String, Object> response = new HashMap<>();

        if (token == null || token.isEmpty()) {
            response.put("valid", false);
            response.put("message", "Token is required");
            return ResponseEntity.badRequest().body(response);
        }

        boolean isValid = jwtUtil.validateToken(token);
        response.put("valid", isValid);

        if (isValid) {
            Long userId = jwtUtil.extractUserId(token);
            String role = jwtUtil.extractRole(token);
            response.put("userId", userId);
            response.put("role", role);
            response.put("message", "Token is valid");
        } else {
            response.put("message", "Token is invalid or expired");
        }

        return ResponseEntity.ok(response);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenRequest {
        private Long userId;
        private String role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenResponse {
        private String token;
        private Long userId;
        private String role;
        private Long expiresIn;
        private String tokenType;
    }
}

