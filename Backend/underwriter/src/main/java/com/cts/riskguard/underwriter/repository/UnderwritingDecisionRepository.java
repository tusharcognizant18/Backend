package com.cts.riskguard.underwriter.repository;

import com.cts.riskguard.underwriter.entity.UnderwritingDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for UnderwritingDecision entity.
 */
@Repository
public interface UnderwritingDecisionRepository extends JpaRepository<UnderwritingDecision, Long> {

    List<UnderwritingDecision> findByApplicationId(Long applicationId);

    List<UnderwritingDecision> findByUnderwriterId(Long underwriterId);

    List<UnderwritingDecision> findByUnderwriterIdOrderByDecisionDateDesc(Long underwriterId);
}

