package com.cts.riskguard.apigateway;

import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class GatewayErrorConfig {

    @Bean
    public ErrorWebExceptionHandler customErrorWebExceptionHandler() {
        return (exchange, ex) -> {
            if (exchange.getResponse().isCommitted()) {
                return Mono.error(ex);
            }

            exchange.getResponse().setStatusCode(HttpStatus.NOT_FOUND);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 404);
            errorResponse.put("error", "Not Found");
            errorResponse.put("message", "The requested path does not exist");
            errorResponse.put("path", exchange.getRequest().getPath().value());
            errorResponse.put("availableEndpoints", new String[]{
                "POST /auth/login",
                "POST /auth/register",
                "GET  /api/underwriters",
                "GET  /api/underwriter/decisions",
                "GET  /api/underwriter/dashboard",
                "GET  /api/underwriter-preferences",
                "GET  /api/underwriter-rules",
                "GET  /api/risk/assessments",
                "GET  /api/risk/rules",
                "GET  /api/applications",
                "GET  /api/policies",
                "GET  /api/customers/profile?id={id}",
                "GET  /api/products",
                "GET  /api/riskReports"
            });
            errorResponse.put("help", "Visit http://localhost:8000/ to see all available endpoints");

            try {
                ObjectMapper objectMapper = new ObjectMapper();
                byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);
                DataBufferFactory bufferFactory = exchange.getResponse().bufferFactory();
                return exchange.getResponse().writeWith(
                    Mono.just(bufferFactory.wrap(bytes))
                );
            } catch (Exception e) {
                return Mono.error(e);
            }
        };
    }
}




