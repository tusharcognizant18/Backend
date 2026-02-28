package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating/updating underwriter preferences.
  * Matches frontend db.json structure exactly.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreferenceRequest {

    private Boolean emailNotifications;
    private Boolean dailyReportEmail;
}

