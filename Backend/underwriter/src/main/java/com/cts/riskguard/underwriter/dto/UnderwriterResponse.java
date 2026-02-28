package com.cts.riskguard.underwriter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for returning underwriter profile information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnderwriterResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String department;
    private Integer experience;
}

