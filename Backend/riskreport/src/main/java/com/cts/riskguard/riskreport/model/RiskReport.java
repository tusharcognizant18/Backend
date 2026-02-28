package com.cts.riskguard.riskreport.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "risk_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String reportName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportType reportType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus reportStatus;

    @Column(length = 2000)
    private String description;

    private String generatedBy;

    private LocalDateTime generationStartTime;
    private LocalDateTime generationEndTime;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String reportData;

    private String fileUrl;
    private Integer totalRecordsAnalyzed;
    private Double averageRiskScore;
    private Integer highRiskCount;
    private Integer mediumRiskCount;
    private Integer lowRiskCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

