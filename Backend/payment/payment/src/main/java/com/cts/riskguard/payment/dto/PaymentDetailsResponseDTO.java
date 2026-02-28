package com.cts.riskguard.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDetailsResponseDTO {

    private String paymentType;

    // Masked value only (never raw)
    private String cardNumber;

    private String cardHolderName;

    private String expiryDate;

    private String upiId;

    private String upiProvider;

    private String accountNumber;

    private String ifscCode;

    private String bankAccountHolder;
}

