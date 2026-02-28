package com.cts.riskguard.riskreport.service;

import com.cts.riskguard.riskreport.dto.RiskReportDTO;
import com.cts.riskguard.riskreport.model.ReportStatus;
import com.cts.riskguard.riskreport.model.ReportType;
import com.cts.riskguard.riskreport.model.RiskReport;
import com.cts.riskguard.riskreport.repository.RiskReportRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RiskReportService {
    private final RiskReportRepository riskReportRepository;

    public List<RiskReport> getAllReports() {
        return riskReportRepository.findAll();
    }

    public RiskReport getReportById(Long id) {
        return riskReportRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("RiskReport not found with id: " + id));
    }

    public List<RiskReport> getReportsByType(ReportType type) {
        return riskReportRepository.findByReportType(type);
    }

    public List<RiskReport> getReportsByStatus(ReportStatus status) {
        return riskReportRepository.findByReportStatus(status);
    }

    public List<RiskReport> getReportsByDateRange(LocalDateTime start, LocalDateTime end) {
        return riskReportRepository.findByCreatedAtBetween(start, end);
    }

    public RiskReport createReport(RiskReportDTO dto) {
        RiskReport report = RiskReport.builder()
                .reportName(dto.getReportName())
                .reportType(dto.getReportType())
                .reportStatus(ReportStatus.PENDING)
                .description(dto.getDescription())
                .generatedBy(dto.getGeneratedBy())
                .generationStartTime(dto.getGenerationStartTime())
                .generationEndTime(dto.getGenerationEndTime())
                .reportData(dto.getReportData())
                .fileUrl(dto.getFileUrl())
                .totalRecordsAnalyzed(dto.getTotalRecordsAnalyzed())
                .averageRiskScore(dto.getAverageRiskScore())
                .highRiskCount(dto.getHighRiskCount())
                .mediumRiskCount(dto.getMediumRiskCount())
                .lowRiskCount(dto.getLowRiskCount())
                .build();
        return riskReportRepository.save(report);
    }

    @Transactional
    public RiskReport updateReport(Long id, RiskReportDTO dto) {
        RiskReport report = getReportById(id);
        report.setReportName(dto.getReportName());
        report.setReportType(dto.getReportType());
        report.setReportStatus(dto.getReportStatus());
        report.setDescription(dto.getDescription());
        report.setGeneratedBy(dto.getGeneratedBy());
        report.setGenerationStartTime(dto.getGenerationStartTime());
        report.setGenerationEndTime(dto.getGenerationEndTime());
        report.setReportData(dto.getReportData());
        report.setFileUrl(dto.getFileUrl());
        report.setTotalRecordsAnalyzed(dto.getTotalRecordsAnalyzed());
        report.setAverageRiskScore(dto.getAverageRiskScore());
        report.setHighRiskCount(dto.getHighRiskCount());
        report.setMediumRiskCount(dto.getMediumRiskCount());
        report.setLowRiskCount(dto.getLowRiskCount());
        return riskReportRepository.save(report);
    }

    public void deleteReport(Long id) {
        riskReportRepository.deleteById(id);
    }

    @Async
    @Transactional
    public void generateReport(Long id) {
        RiskReport report = getReportById(id);
        report.setReportStatus(ReportStatus.GENERATING);
        riskReportRepository.save(report);
        try {
            // Simulate report generation
            Thread.sleep(2000);
            report.setReportStatus(ReportStatus.COMPLETED);
            report.setGenerationEndTime(LocalDateTime.now());
            // Optionally update reportData, fileUrl, etc.
        } catch (Exception e) {
            report.setReportStatus(ReportStatus.FAILED);
        }
        riskReportRepository.save(report);
    }
}

