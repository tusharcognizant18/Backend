package com.cts.riskguard.riskengine.repository;

import com.cts.riskguard.riskengine.entity.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {

    List<RiskAssessment> findByApplicationId(Long applicationId);

    List<RiskAssessment> findByCustomerId(Long customerId);

    RiskAssessment findFirstByApplicationIdOrderByCreatedAtDesc(Long applicationId);

    List<RiskAssessment> findByRiskLevelOrderByCreatedAtDesc(String riskLevel);

    List<RiskAssessment> findByStatusOrderByCreatedAtDesc(String status);

    List<RiskAssessment> findByAssessmentTypeOrderByCreatedAtDesc(String assessmentType);
}

