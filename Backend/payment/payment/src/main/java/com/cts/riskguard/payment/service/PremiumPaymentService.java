package com.cts.riskguard.payment.service;

import com.cts.riskguard.payment.dto.PaymentRequestDTO;
import com.cts.riskguard.payment.dto.PremiumPaymentCreateRequestDTO;
import com.cts.riskguard.payment.dto.PremiumPaymentResponseDTO;

import java.util.List;

public interface PremiumPaymentService {

    List<PremiumPaymentResponseDTO> getAll(Long customerId);

    PremiumPaymentResponseDTO getById(String id);

    PremiumPaymentResponseDTO getByPolicyId(String policyId);

    PremiumPaymentResponseDTO create(PremiumPaymentCreateRequestDTO request);

    PremiumPaymentResponseDTO pay(String id, PaymentRequestDTO request);
}

