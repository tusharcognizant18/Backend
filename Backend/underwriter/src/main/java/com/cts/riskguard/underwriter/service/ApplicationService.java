package com.cts.riskguard.underwriter.service;

import com.cts.riskguard.underwriter.dto.ApplicationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Mock Application Service - provides sample applications for review.
 * In production, this would integrate with a dedicated Application Service via REST/message queue.
 */
@Service
@Slf4j
public class ApplicationService {

    /**
     * Get mock applications for underwriter review.
     * In production, this would call the Application Service API.
     */
    public List<ApplicationResponse> getApplicationsForReview(Long underwriterId) {
        log.info("Fetching applications for underwriter: {}", underwriterId);

        List<ApplicationResponse> applications = new ArrayList<>();

        // Mock data - in production, call actual Application Service
        applications.add(ApplicationResponse.builder()
                .id(1L)
                .customerName("John Smith")
                .policyType("Life Insurance")
                .amount(100000.0)
                .status("PENDING_REVIEW")
                .submittedDate(LocalDateTime.now().minusDays(2))
                .build());

        applications.add(ApplicationResponse.builder()
                .id(2L)
                .customerName("Jane Doe")
                .policyType("Health Insurance")
                .amount(50000.0)
                .status("PENDING_REVIEW")
                .submittedDate(LocalDateTime.now().minusDays(1))
                .build());

        applications.add(ApplicationResponse.builder()
                .id(3L)
                .customerName("Robert Johnson")
                .policyType("Auto Insurance")
                .amount(25000.0)
                .status("PENDING_REVIEW")
                .submittedDate(LocalDateTime.now())
                .build());

        return applications;
    }

    /**
     * Get application details by ID.
     * In production, this would call the Application Service API.
     */
    public ApplicationResponse getApplicationDetails(Long applicationId) {
        log.info("Fetching application details for ID: {}", applicationId);

        // Mock data
        return ApplicationResponse.builder()
                .id(applicationId)
                .customerName("Customer for App " + applicationId)
                .policyType("Insurance Product")
                .amount(75000.0)
                .status("PENDING_REVIEW")
                .submittedDate(LocalDateTime.now().minusDays(3))
                .build();
    }

    /**
     * Get application by ID.
     */
    public Optional<ApplicationResponse> findById(Long applicationId) {
        log.info("Finding application with ID: {}", applicationId);
        return Optional.of(getApplicationDetails(applicationId));
    }
}

