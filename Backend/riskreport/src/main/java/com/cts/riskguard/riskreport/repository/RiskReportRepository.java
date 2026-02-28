package com.cts.riskguard.riskreport.repository;

import com.cts.riskguard.riskreport.model.RiskReport;
import com.cts.riskguard.riskreport.model.ReportType;
import com.cts.riskguard.riskreport.model.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RiskReportRepository extends JpaRepository<RiskReport, Long> {
    List<RiskReport> findByReportType(ReportType type);
    List<RiskReport> findByReportStatus(ReportStatus status);
    List<RiskReport> findByGeneratedBy(String userId);
    List<RiskReport> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}

