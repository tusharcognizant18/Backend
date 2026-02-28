package com.cts.application.demo.dto;

import java.time.LocalDate;
import java.util.List;

public record ApplicationRequest(
    Long customerId,
    String name,
    String email,
    LocalDate dob,
    String phone,
    String productType,
    String coverage,
    String insuranceType,
    String vehicleType,
    Integer vehicleYear,
    String drivingHistory,
    String medicalHistory,
    String preExistingConditions,
    String currentMedications,
    String previousClaims,
    LocalDate appliedDate,
    List<DocumentData> documents
) {
    public record DocumentData(
        String name,
        Long size,
        String type,
        String content,
        String url,
        String path
    ) {}
}
