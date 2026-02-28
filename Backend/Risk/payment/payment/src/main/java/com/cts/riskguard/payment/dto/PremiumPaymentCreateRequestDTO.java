package com.cts.riskguard.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PremiumPaymentCreateRequestDTO {

    @NotBlank
    private String policyId;

    @NotNull
    private Long customerId;

    private Double amount;
    private Double basePremium;
    private Double taxAmount;
    private Double finalAmount;

    private String status;

    private LocalDate dueDate;
}

