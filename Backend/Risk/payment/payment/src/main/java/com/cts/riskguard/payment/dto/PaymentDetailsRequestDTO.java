package com.cts.riskguard.payment.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDetailsRequestDTO {

    // Field names MUST match the frontend payload
    // Optional - only validated if provided and not empty
    @Pattern(regexp = "^$|^[0-9]{12,19}$", message = "card must be 12-19 digits if provided")
    private String card;

    private String holder;

    private String exp;

    // CRITICAL: accept for validation but NEVER persist
    // Optional - only validated if provided and not empty
    @Pattern(regexp = "^$|^[0-9]{3,4}$", message = "cvv must be 3-4 digits if provided")
    private String cvv;

    private String upi;

    private String upiProvider;

    private String account;

    private String ifsc;
}

