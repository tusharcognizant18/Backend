package com.cts.riskguard.payment.repository;

import com.cts.riskguard.payment.entity.PremiumPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PremiumPaymentRepository extends JpaRepository<PremiumPayment, String> {
    List<PremiumPayment> findByCustomerId(Long customerId);

    java.util.Optional<PremiumPayment> findTopByPolicyIdOrderByCreatedAtDesc(String policyId);
}
