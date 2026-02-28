package com.cts.policies.demo.controller;

import com.cts.policies.demo.dto.CreatePolicyRequest;
import com.cts.policies.demo.dto.PolicyRenewalDatesResponse;
import com.cts.policies.demo.entity.Policy;
import com.cts.policies.demo.service.PolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {
    private final PolicyService policyService;

    @PostMapping
    public ResponseEntity<Policy> createPolicy(@Valid @RequestBody CreatePolicyRequest body) {
        Policy policy = policyService.createPolicy(
                body.applicationId(),
                body.customerId(),
                body.productType(),
                body.insuranceType(),
                body.coverage(),
                body.coverageAmount(),
                body.premium(),
                body.basePremium(),
                body.riskFactor(),
                body.coverageMultiplier(),
                body.riskScore(),
                body.startDate(),
                body.endDate(),
                body.renewalDate(),
                body.issuedDate(),
                body.issueBy(),
                body.termsAccepted(),
                body.exclusions()
        );
        return ResponseEntity.ok(policy);
    }

    @GetMapping
    public ResponseEntity<List<Policy>> getAllPolicies() {
        return ResponseEntity.ok(policyService.getAllPolicies());
    }

    @GetMapping("/{policyId}")
    public ResponseEntity<Policy> getPolicyById(@PathVariable String policyId) {
        return ResponseEntity.ok(policyService.getPolicyById(policyId));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Policy>> getPoliciesByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(policyService.getPoliciesByCustomer(customerId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Policy>> getPoliciesByStatus(@PathVariable String status) {
        return ResponseEntity.ok(policyService.getPoliciesByStatus(status));
    }

    @GetMapping("/{policyId}/renewal-dates")
    public ResponseEntity<PolicyRenewalDatesResponse> getRenewalDates(@PathVariable String policyId) {
        Policy policy = policyService.getPolicyById(policyId);
        return ResponseEntity.ok(new PolicyRenewalDatesResponse(
                policy.getId(),
                policy.getStatus() == null ? null : policy.getStatus().name(),
                policy.getProductType(),
                policy.getInsuranceType(),
                policy.getStartDate(),
                policy.getEndDate(),
                policy.getRenewalDate()
        ));
    }

    @PutMapping("/{policyId}/status")
    public ResponseEntity<Policy> updatePolicyStatus(@PathVariable String policyId,
                                                      @RequestParam String newStatus) {
        return ResponseEntity.ok(policyService.updatePolicyStatus(policyId, newStatus));
    }
}
