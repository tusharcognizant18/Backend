package com.cts.policies.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreatePolicyRequest(
        @NotNull Long applicationId,
        @NotNull Long customerId,
        @NotBlank String productType,
        String insuranceType,
        @NotBlank String coverage,
        Double coverageAmount,
        Double premium,
        Double basePremium,
        Double riskFactor,
        Double coverageMultiplier,
        Integer riskScore,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        LocalDate renewalDate,
        LocalDate issuedDate,
        String issueBy,
        Boolean termsAccepted,
        String exclusions
) {
}

