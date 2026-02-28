package com.cts.policies.demo.service.impl;

import com.cts.policies.demo.entity.Policy;
import com.cts.policies.demo.entity.Policy.PolicyStatus;
import com.cts.policies.demo.exception.PolicyNotFoundException;
import com.cts.policies.demo.repository.PolicyRepository;
import com.cts.policies.demo.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyServiceImpl implements PolicyService {
    private final PolicyRepository policyRepository;

    @Override
    @Transactional
    public Policy createPolicy(Long applicationId,
                               Long customerId,
                               String productType,
                               String insuranceType,
                               String coverage,
                               Double coverageAmount,
                               Double premium,
                               Double basePremium,
                               Double riskFactor,
                               Double coverageMultiplier,
                               Integer riskScore,
                               LocalDate startDate,
                               LocalDate endDate,
                               LocalDate renewalDate,
                               LocalDate issuedDate,
                               String issueBy,
                               Boolean termsAccepted,
                               String exclusions) {

        String id = generatePolicyId(customerId);

        double finalPremium = calculateFinalPremium(basePremium, riskFactor, coverageMultiplier);
        if (finalPremium <= 0.0 && premium != null && premium > 0.0) {
            // If caller provided premium but calc inputs are missing, accept it.
            finalPremium = premium;
        }
        if (finalPremium <= 0.0) {
            throw new IllegalArgumentException("premium could not be determined; provide basePremium, riskFactor, coverageMultiplier (or premium)");
        }

        LocalDate effectiveRenewalDate = renewalDate != null ? renewalDate : calculateRenewalDate(endDate);
        LocalDate effectiveIssuedDate = issuedDate != null ? issuedDate : LocalDate.now();
        String effectiveIssueBy = (issueBy == null || issueBy.isBlank()) ? "UNDERWRITING_SYSTEM" : issueBy;
        boolean effectiveTermsAccepted = termsAccepted == null || termsAccepted;

        Policy policy = Policy.builder()
                .id(id)
                .applicationId(applicationId)
                .customerId(customerId)
                .productType(productType)
                .insuranceType(insuranceType)
                .coverage(coverage)
                .coverageAmount(coverageAmount)
                .premium(finalPremium)
                .basePremium(basePremium)
                .riskFactor(riskFactor)
                .coverageMultiplier(coverageMultiplier)
                .riskScore(riskScore)
                .status(PolicyStatus.active)
                .startDate(startDate)
                .endDate(endDate)
                .renewalDate(effectiveRenewalDate)
                .issuedDate(effectiveIssuedDate)
                .issueBy(effectiveIssueBy)
                .termsAccepted(effectiveTermsAccepted)
                .exclusions(exclusions)
                .build();

        return policyRepository.save(policy);
    }

    @Override
    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    @Override
    public List<Policy> getPoliciesByCustomer(Long customerId) {
        return policyRepository.findByCustomerId(customerId);
    }

    @Override
    public Policy getPolicyById(String policyId) {
        return policyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyId));
    }

    @Override
    public List<Policy> getPoliciesByStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status is required");
        }
        String normalized = status.trim().toLowerCase();
        try {
            PolicyStatus enumStatus = PolicyStatus.valueOf(normalized);
            return policyRepository.findByStatus(enumStatus);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid status. Allowed: active, expired, lapsed");
        }
    }

    @Override
    @Transactional
    public Policy updatePolicyStatus(String policyId, String newStatus) {
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("status is required");
        }

        Policy policy = getPolicyById(policyId);

        String normalized = newStatus.trim().toLowerCase();
        if (!("expired".equals(normalized) || "lapsed".equals(normalized) || "active".equals(normalized))) {
            throw new IllegalArgumentException("Invalid status. Allowed: active, expired, lapsed");
        }

        // Only allow: active -> expired OR active -> lapsed
        if (policy.getStatus() != PolicyStatus.active) {
            throw new IllegalArgumentException("Invalid status transition: only active policies can change status");
        }
        if ("active".equals(normalized)) {
            throw new IllegalArgumentException("Invalid status transition: active -> active is not allowed");
        }

        policy.setStatus(PolicyStatus.valueOf(normalized));
        return policyRepository.save(policy);
    }

    @Override
    @Transactional
    public Policy expirePolicy(String policyId) {
        return updatePolicyStatus(policyId, "expired");
    }

    @Override
    @Transactional
    public Policy lapsePolicy(String policyId) {
        return updatePolicyStatus(policyId, "lapsed");
    }

    @Override
    @Transactional
    public Policy renewPolicy(String policyId, LocalDate newEndDate, LocalDate newRenewalDate) {
        if (newEndDate == null || newRenewalDate == null) {
            throw new IllegalArgumentException("newEndDate and newRenewalDate are required");
        }

        Policy policy = getPolicyById(policyId);
        policy.setEndDate(newEndDate);
        policy.setRenewalDate(newRenewalDate);
        return policyRepository.save(policy);
    }

    // --- Private Calculation Methods ---
    private double calculateFinalPremium(Double basePremium, Double riskFactor, Double coverageMultiplier) {
        if (basePremium == null || riskFactor == null || coverageMultiplier == null) return 0.0;
        return basePremium * riskFactor * coverageMultiplier;
    }

    private LocalDate calculateRenewalDate(LocalDate endDate) {
        return endDate != null ? endDate.plusYears(1) : null;
    }

    private String generatePolicyId(Long customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException("customerId is required");
        }
        return "POL-" + customerId + "-" + System.currentTimeMillis();
    }
}
