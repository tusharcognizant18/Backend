package com.cts.riskguard.payment.entity;

import com.cts.riskguard.payment.crypto.StringCryptoConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payment_details")
public class PaymentDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Foreign key reference to PremiumPayment.id.
     *
     * Kept as a scalar String for simplicity and to match your requirement.
     */
    @Column(nullable = false)
    private String paymentId;

    private String paymentType;

    @Convert(converter = StringCryptoConverter.class)
    private String cardNumber;

    private String cardHolderName;

    private String expiryDate;

    @Convert(converter = StringCryptoConverter.class)
    private String upiId;

    private String upiProvider;

    @Convert(converter = StringCryptoConverter.class)
    private String accountNumber;

    private String ifscCode;

    private String bankAccountHolder;

    // CRITICAL: CVV must never be stored. No CVV field/column here.
}

