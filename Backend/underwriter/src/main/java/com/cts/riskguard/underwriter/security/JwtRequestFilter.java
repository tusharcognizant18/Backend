package com.cts.riskguard.underwriter.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

/**
 * JWT Request Filter to validate JWT tokens from Authorization header.
 * Only validates tokens if present. Spring Security handles authentication requirements.
 */
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String authorizationHeader = request.getHeader("Authorization");

            // Only process if Authorization header exists and starts with "Bearer "
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                String token = authorizationHeader.substring(7);

                try {
                    if (jwtUtil.validateToken(token)) {
                        Long userId = jwtUtil.extractUserId(token);
                        String role = jwtUtil.extractRole(token);

                        // Set request attributes for controller access
                        request.setAttribute("userId", userId);
                        request.setAttribute("role", role);

                        // Create authentication token with role as authority
                        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
                        if (role != null && !role.isEmpty()) {
                            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                        }

                        UsernamePasswordAuthenticationToken authenticationToken =
                                new UsernamePasswordAuthenticationToken(userId, null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    } else {
                        logger.warn("Invalid JWT token");
                    }
                } catch (Exception e) {
                    logger.error("Error validating JWT token", e);
                }
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication", e);
        }

        filterChain.doFilter(request, response);
    }
}

