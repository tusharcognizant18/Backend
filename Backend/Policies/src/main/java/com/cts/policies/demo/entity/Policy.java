package com.cts.policies.demo.entity;

import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "policies", indexes = {
        @jakarta.persistence.Index(name = "idx_customer_id", columnList = "customerId"),
        @jakarta.persistence.Index(name = "idx_status", columnList = "status"),
        @jakarta.persistence.Index(name = "idx_product_type", columnList = "productType")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy {
    @Id
    @Column(length = 50)
    private String id; // POL-{customerId}-{timestamp}

    @Column(name = "applicationId", nullable = false)
    private Long applicationId;

    @Column(name = "customerId", nullable = false)
    private Long customerId;

    @Column(name = "productType", nullable = false, length = 50)
    private String productType; // health, motor, life

    @Column(name = "insuranceType", length = 50)
    private String insuranceType; // health, motor, life

    @Column(name = "coverage", nullable = false, length = 50)
    private String coverage; // basic, standard, premium, comprehensive

    @Column(name = "coverageAmount")
    private Double coverageAmount;

    @Column(name = "premium", nullable = false)
    private Double premium;

    @Column(name = "basePremium")
    private Double basePremium;

    @Column(name = "riskFactor")
    private Double riskFactor;

    @Column(name = "coverageMultiplier")
    private Double coverageMultiplier;

    @Column(name = "riskScore")
    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private PolicyStatus status = PolicyStatus.active;

    @Column(name = "startDate", nullable = false)
    private LocalDate startDate;

    @Column(name = "endDate", nullable = false)
    private LocalDate endDate;

    @Column(name = "renewalDate")
    private LocalDate renewalDate;

    @Column(name = "issuedDate")
    private LocalDate issuedDate;

    @Column(name = "issueBy", length = 100)
    private String issueBy;

    @Column(name = "termsAccepted")
    private Boolean termsAccepted = true;

    @Lob
    @Column(name = "exclusions", columnDefinition = "json")
    private String exclusions;

    @CreatedDate
    @Column(name = "createdAt", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    public enum PolicyStatus {
        active, expired, lapsed
    }
}
