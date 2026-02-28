package com.cts.riskguard.riskreport.repository;

import com.cts.riskguard.riskreport.model.DbJsonRiskReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DbJsonRiskReportRepository extends JpaRepository<DbJsonRiskReport, Long> {
}

