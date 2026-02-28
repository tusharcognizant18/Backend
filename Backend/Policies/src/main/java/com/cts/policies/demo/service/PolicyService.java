package com.cts.policies.demo.service;

import com.cts.policies.demo.entity.Policy;

import java.time.LocalDate;
import java.util.List;

public interface PolicyService {
    Policy createPolicy(Long applicationId,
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
                        String exclusions);

    List<Policy> getAllPolicies();

    List<Policy> getPoliciesByCustomer(Long customerId);

    Policy getPolicyById(String policyId);

    List<Policy> getPoliciesByStatus(String status);

    Policy updatePolicyStatus(String policyId, String newStatus);

    Policy expirePolicy(String policyId);

    Policy lapsePolicy(String policyId);

    Policy renewPolicy(String policyId, LocalDate newEndDate, LocalDate newRenewalDate);
}
