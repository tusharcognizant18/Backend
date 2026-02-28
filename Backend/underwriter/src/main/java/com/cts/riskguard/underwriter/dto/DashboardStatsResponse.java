package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for returning dashboard statistics.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {

    private Long totalApplicationsReviewed;
    private Long pendingApplications;
    private Long approvedCount;
    private Long declinedCount;
    private Double averageProcessingTime;
}

