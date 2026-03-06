package com.cts.riskguard.product.product.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");

        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        response.put("message", errors);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleJsonParseException(HttpMessageNotReadableException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Invalid Request Body");

        String message = ex.getMessage();
        // Extract a cleaner error message for enum parsing issues
        if (message != null && message.contains("Cannot deserialize value of type")) {
            if (message.contains("ProductType")) {
                response.put("message", "Invalid productType. Allowed values: HEALTH, LIFE, MOTOR");
            } else if (message.contains("CoverageLevel")) {
                response.put("message", "Invalid coverageLevel. Allowed values: BASIC, STANDARD, PREMIUM");
            } else {
                response.put("message", "Invalid JSON format: " + extractRelevantMessage(message));
            }
        } else {
            response.put("message", "Unable to parse request body");
        }

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("error", "Internal Server Error");
        response.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    private String extractRelevantMessage(String fullMessage) {
        // Try to extract just the relevant part of the error message
        int fromIndex = fullMessage.indexOf("from String");
        if (fromIndex > 0) {
            int endIndex = fullMessage.indexOf(";", fromIndex);
            if (endIndex > fromIndex) {
                return fullMessage.substring(fromIndex, endIndex);
            }
        }
        return fullMessage.length() > 200 ? fullMessage.substring(0, 200) + "..." : fullMessage;
    }
}

