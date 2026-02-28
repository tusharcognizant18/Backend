package com.cts.riskguard.payment.repository;

import com.cts.riskguard.payment.entity.PaymentDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentDetailsRepository extends JpaRepository<PaymentDetails, Long> {
    Optional<PaymentDetails> findTopByPaymentIdOrderByIdDesc(String paymentId);
}

