package com.cts.riskguard.payment.service;

import com.cts.riskguard.payment.dto.*;
import com.cts.riskguard.payment.entity.PaymentDetails;
import com.cts.riskguard.payment.entity.PremiumPayment;
import com.cts.riskguard.payment.exception.NotFoundException;
import com.cts.riskguard.payment.repository.PaymentDetailsRepository;
import com.cts.riskguard.payment.repository.PremiumPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PremiumPaymentServiceImpl implements PremiumPaymentService {

    private final PremiumPaymentRepository premiumPaymentRepository;
    private final PaymentDetailsRepository paymentDetailsRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PremiumPaymentResponseDTO> getAll(Long customerId) {
        List<PremiumPayment> payments = (customerId == null)
                ? premiumPaymentRepository.findAll()
                : premiumPaymentRepository.findByCustomerId(customerId);

        return payments.stream().map(this::toResponseDTOWithDetails).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PremiumPaymentResponseDTO getById(String id) {
        PremiumPayment payment = premiumPaymentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("PremiumPayment not found: " + id));
        return toResponseDTOWithDetails(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PremiumPaymentResponseDTO getByPolicyId(String policyId) {
        PremiumPayment payment = premiumPaymentRepository.findTopByPolicyIdOrderByCreatedAtDesc(policyId)
                .orElseThrow(() -> new NotFoundException("No payment found for policy: " + policyId));
        return toResponseDTOWithDetails(payment);
    }

    @Override
    @Transactional
    public PremiumPaymentResponseDTO create(PremiumPaymentCreateRequestDTO request) {
        String id = "PAY-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 10);

        PremiumPayment payment = PremiumPayment.builder()
                .id(id)
                .policyId(request.getPolicyId())
                .customerId(request.getCustomerId())
                .amount(request.getAmount())
                .basePremium(request.getBasePremium())
                .taxAmount(request.getTaxAmount())
                .finalAmount(request.getFinalAmount())
                .status(request.getStatus() == null ? "UNPAID" : request.getStatus())
                .dueDate(request.getDueDate())
                .paymentMethod(null)
                .transactionId(null)
                .paymentDate(null)
                .build();

        PremiumPayment saved = premiumPaymentRepository.save(payment);
        return toResponseDTOWithDetails(saved);
    }

    @Override
    @Transactional
    public PremiumPaymentResponseDTO pay(String id, PaymentRequestDTO request) {
        PremiumPayment payment = premiumPaymentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("PremiumPayment not found: " + id));

        PaymentDetailsRequestDTO detailsDto = request.getPaymentDetails();

        // Basic validation: for card payments ensure CVV present (but never persist it)
        if ("card".equalsIgnoreCase(request.getPaymentMethod())) {
            if (detailsDto.getCard() == null || detailsDto.getCard().isBlank()) {
                throw new IllegalArgumentException("paymentDetails.card is required for card payments");
            }
            if (detailsDto.getCvv() == null || detailsDto.getCvv().isBlank()) {
                throw new IllegalArgumentException("paymentDetails.cvv is required for card payments");
            }
        }

        String txnId = "TXN-" + UUID.randomUUID();

        payment.setStatus("PAID");
        payment.setPaymentDate(request.getPaymentDate() == null ? LocalDateTime.now() : request.getPaymentDate());
        payment.setTransactionId(txnId);
        payment.setPaymentMethod(request.getPaymentMethod());

        premiumPaymentRepository.save(payment);

        PaymentDetails details = PaymentDetails.builder()
                .paymentId(payment.getId())
                .paymentType(request.getPaymentMethod())
                .cardNumber(blankToNull(detailsDto.getCard()))
                .cardHolderName(blankToNull(detailsDto.getHolder()))
                .expiryDate(blankToNull(detailsDto.getExp()))
                .upiId(blankToNull(detailsDto.getUpi()))
                .upiProvider(blankToNull(detailsDto.getUpiProvider()))
                .accountNumber(blankToNull(detailsDto.getAccount()))
                .ifscCode(blankToNull(detailsDto.getIfsc()))
                .bankAccountHolder(blankToNull(detailsDto.getHolder()))
                .build();

        paymentDetailsRepository.save(details);

        return toResponseDTOWithDetails(payment);
    }

    private PremiumPaymentResponseDTO toResponseDTOWithDetails(PremiumPayment payment) {
        PaymentDetailsResponseDTO detailsDto = paymentDetailsRepository.findTopByPaymentIdOrderByIdDesc(payment.getId())
                .map(this::toPaymentDetailsResponse)
                .orElse(null);

        return PremiumPaymentResponseDTO.builder()
                .id(payment.getId())
                .policyId(payment.getPolicyId())
                .customerId(payment.getCustomerId())
                .amount(payment.getAmount())
                .basePremium(payment.getBasePremium())
                .taxAmount(payment.getTaxAmount())
                .finalAmount(payment.getFinalAmount())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .transactionId(payment.getTransactionId())
                .dueDate(payment.getDueDate())
                .paymentDate(payment.getPaymentDate())
                .reminders(payment.getReminders())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .paymentDetails(detailsDto)
                .build();
    }

    private PaymentDetailsResponseDTO toPaymentDetailsResponse(PaymentDetails details) {
        return PaymentDetailsResponseDTO.builder()
                .paymentType(details.getPaymentType())
                .cardNumber(maskCard(details.getCardNumber()))
                .cardHolderName(details.getCardHolderName())
                .expiryDate(details.getExpiryDate())
                .upiId(maskUpi(details.getUpiId()))
                .upiProvider(details.getUpiProvider())
                .accountNumber(maskAccount(details.getAccountNumber()))
                .ifscCode(details.getIfscCode())
                .bankAccountHolder(details.getBankAccountHolder())
                .build();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    private static String maskCard(String card) {
        if (card == null || card.isBlank()) return null;
        String digits = card.replaceAll("[^0-9]", "");
        if (digits.length() <= 4) return "XXXX";
        String last4 = digits.substring(digits.length() - 4);
        return "XXXX-XXXX-XXXX-" + last4;
    }

    private static String maskAccount(String account) {
        if (account == null || account.isBlank()) return null;
        String digits = account.replaceAll("[^0-9]", "");
        if (digits.length() <= 4) return "XXXX";
        String last4 = digits.substring(digits.length() - 4);
        return "XXXXXX" + last4;
    }

    private static String maskUpi(String upi) {
        if (upi == null || upi.isBlank()) return null;
        int at = upi.indexOf('@');
        if (at <= 1) return "****";
        return upi.charAt(0) + "***" + upi.substring(at);
    }
}

