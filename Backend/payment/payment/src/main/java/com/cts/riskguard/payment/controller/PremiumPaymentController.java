package com.cts.riskguard.payment.controller;

import com.cts.riskguard.payment.dto.PaymentRequestDTO;
import com.cts.riskguard.payment.dto.PremiumPaymentCreateRequestDTO;
import com.cts.riskguard.payment.dto.PremiumPaymentResponseDTO;
import com.cts.riskguard.payment.service.PremiumPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/premiumPayments")
@RequiredArgsConstructor
public class PremiumPaymentController {

    private final PremiumPaymentService premiumPaymentService;

    @GetMapping
    public List<PremiumPaymentResponseDTO> getAll(@RequestParam(required = false) Long customerId) {
        return premiumPaymentService.getAll(customerId);
    }

    @GetMapping("/{id}")
    public PremiumPaymentResponseDTO getById(@PathVariable String id) {
        return premiumPaymentService.getById(id);
    }

    @GetMapping("/policy/{policyId}")
    public PremiumPaymentResponseDTO getByPolicyId(@PathVariable String policyId) {
        return premiumPaymentService.getByPolicyId(policyId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PremiumPaymentResponseDTO create(@Valid @RequestBody PremiumPaymentCreateRequestDTO request) {
        return premiumPaymentService.create(request);
    }

    @PutMapping("/{id}")
    public PremiumPaymentResponseDTO pay(@PathVariable String id, @Valid @RequestBody PaymentRequestDTO request) {
        return premiumPaymentService.pay(id, request);
    }
}

