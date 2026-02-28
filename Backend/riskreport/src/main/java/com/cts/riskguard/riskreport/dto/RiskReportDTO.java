package com.cts.riskguard.riskreport.dto;

import com.cts.riskguard.riskreport.model.ReportStatus;
import com.cts.riskguard.riskreport.model.ReportType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RiskReportDTO {
    private String reportName;
    private ReportType reportType;
    private ReportStatus reportStatus;
    private String description;
    private String generatedBy;
    private LocalDateTime generationStartTime;
    private LocalDateTime generationEndTime;
    private String reportData;
    private String fileUrl;
    private Integer totalRecordsAnalyzed;
    private Double averageRiskScore;
    private Integer approvalRate;
    private Integer highRiskCount;
    private Integer mediumRiskCount;
    private Integer lowRiskCount;
}
