package com.cts.riskguard.underwriter.repository;

import com.cts.riskguard.underwriter.entity.UnderwriterPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for UnderwriterPreference entity.
 */
@Repository
public interface UnderwriterPreferenceRepository extends JpaRepository<UnderwriterPreference, Long> {

    Optional<UnderwriterPreference> findByUnderwriterId(Long underwriterId);

    boolean existsByUnderwriterId(Long underwriterId);
}

