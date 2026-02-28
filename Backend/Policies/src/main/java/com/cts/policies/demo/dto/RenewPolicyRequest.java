package com.cts.policies.demo.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RenewPolicyRequest(
        @NotNull LocalDate newEndDate,
        @NotNull LocalDate newRenewalDate
) {
}

