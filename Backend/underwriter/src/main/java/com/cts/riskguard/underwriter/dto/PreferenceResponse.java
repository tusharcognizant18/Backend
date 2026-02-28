package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for returning underwriter preference information.
 * Matches frontend db.json structure exactly.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreferenceResponse {

    private Long id;
    private Long underwriterId;
    private Boolean emailNotifications;
    private Boolean dailyReportEmail;
}

