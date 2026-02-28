package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for updating underwriter profile.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnderwriterUpdateRequest {

    private String name;
    private String email;
    private String phone;
    private String department;
    private Integer experience;
}

