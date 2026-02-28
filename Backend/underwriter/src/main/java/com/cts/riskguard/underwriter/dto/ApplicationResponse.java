package com.cts.riskguard.underwriter.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for Application data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ApplicationResponse {
    private Long id;
    private String customerName;
    private String policyType;
    private Double amount;
    private String status;
    private LocalDateTime submittedDate;
}

