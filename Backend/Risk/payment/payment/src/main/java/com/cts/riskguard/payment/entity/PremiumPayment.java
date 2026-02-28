package com.cts.riskguard.payment.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
@Table(name = "premium_payments")
public class PremiumPayment {

    @Id
    private String id;

    private String policyId;

    private Long customerId;

    private Double amount;

    private Double basePremium;

    private Double taxAmount;

    private Double finalAmount;

    private String status;

    private String paymentMethod;

    private String transactionId;

    private LocalDate dueDate;

    private LocalDateTime paymentDate;

    private Integer reminders;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (reminders == null) reminders = 0;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

