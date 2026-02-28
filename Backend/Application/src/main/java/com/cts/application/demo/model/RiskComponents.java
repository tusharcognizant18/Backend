package com.cts.application.demo.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class RiskComponents {
    private Integer ageRisk;
    private Integer vehicleRisk;
    private Integer healthRisk;
    private Integer drivingHistoryRisk;
    private Integer claimHistoryRisk;
    private Integer lifestyleRisk;
}

