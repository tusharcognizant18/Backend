package com.cts.riskguard.underwriter.repository;

import com.cts.riskguard.underwriter.entity.UnderwriterRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for UnderwriterRule entity.
 */
@Repository
public interface UnderwriterRuleRepository extends JpaRepository<UnderwriterRule, Long> {

    List<UnderwriterRule> findByUnderwriterId(Long underwriterId);

    List<UnderwriterRule> findByUnderwriterIdAndProductType(Long underwriterId, String productType);
}

