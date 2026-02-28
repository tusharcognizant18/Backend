package com.cts.application.demo.model;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "applications")
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customerId")
    private Long customerId;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "phone")
    private String phone;

    @Column(name = "productType")
    private String productType;

    @Column(name = "coverage")
    private String coverage;

    @Column(name = "insuranceType")
    private String insuranceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ApplicationStatus status;

    @Column(name = "riskScore")
    private Integer riskScore;

    @Column(name = "premium")
    private Double premium;

    @Column(name = "appliedDate")
    private LocalDate appliedDate;

    @Column(name = "createdAt")
    private LocalDateTime createdAt;

    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    @Column(name = "previousClaims")
    private String previousClaims;

    @Column(name = "rejectionReason")
    private String rejectionReason;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "ageRisk", column = @Column(name = "ageRisk")),
        @AttributeOverride(name = "vehicleRisk", column = @Column(name = "vehicleRisk")),
        @AttributeOverride(name = "healthRisk", column = @Column(name = "healthRisk")),
        @AttributeOverride(name = "drivingHistoryRisk", column = @Column(name = "drivingHistoryRisk")),
        @AttributeOverride(name = "claimHistoryRisk", column = @Column(name = "claimHistoryRisk")),
        @AttributeOverride(name = "lifestyleRisk", column = @Column(name = "lifestyleRisk"))
    })
    private RiskComponents riskComponents;

    @Column(name = "vehicleType")
    private String vehicleType;

    @Column(name = "vehicleYear")
    private Integer vehicleYear;

    @Lob
    @Column(name = "drivingHistory")
    private String drivingHistory;

    @Lob
    @Column(name = "medicalHistory")
    private String medicalHistory;

    @Lob
    @Column(name = "preExistingConditions")
    private String preExistingConditions;

    @Lob
    @Column(name = "currentMedications")
    private String currentMedications;

    // Documents are stored in application_documents table.
    // @Transient = not persisted in this table, but included in JSON response.
    @jakarta.persistence.Transient
    private java.util.List<ApplicationDocument> documents;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (appliedDate == null) {
            appliedDate = LocalDate.now();
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
