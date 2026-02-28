package com.cts.riskguard.underwriter.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entity representing underwriter-specific preferences and settings.
 * Matches frontend db.json structure exactly.
 */
@Entity
@Table(name = "underwriter_preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnderwriterPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long underwriterId;

    @Column(nullable = false)
    private Boolean emailNotifications = true;

    @Column(nullable = false)
    private Boolean dailyReportEmail = false;


    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (emailNotifications == null) {
            emailNotifications = true;
        }
        if (dailyReportEmail == null) {
            dailyReportEmail = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

