package com.cts.riskguard.riskengine.repository;

import com.cts.riskguard.riskengine.entity.RiskRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RiskRuleRepository extends JpaRepository<RiskRule, Long> {

    List<RiskRule> findByProductType(String productType);

    RiskRule findByProductTypeAndScoreMinLessThanEqualAndScoreMaxGreaterThanEqual(
        String productType, Integer score1, Integer score2);
}

