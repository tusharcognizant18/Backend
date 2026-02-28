package com.cts.policies.demo.dto;

import java.time.LocalDate;

/**
 * Read-only projection returned to customers.
 */
public record PolicyRenewalDatesResponse(
        String policyId,
        String status,
        String productType,
        String insuranceType,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate renewalDate
) {
}
