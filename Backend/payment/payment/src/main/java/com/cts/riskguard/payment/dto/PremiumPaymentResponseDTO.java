package com.cts.riskguard.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PremiumPaymentResponseDTO {

    private String id;
    private String policyId;
    private Long customerId;

    private Double amount;
    private Double basePremium;
    private Double taxAmount;
    private Double finalAmount;

    private String status;
    private String paymentMethod;
    private String transactionId;

    private LocalDate dueDate;
    private LocalDateTime paymentDate;

    private Integer reminders;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private PaymentDetailsResponseDTO paymentDetails;
}

