package com.cts.riskguard.underwriter.repository;

import com.cts.riskguard.underwriter.entity.Underwriter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Underwriter entity.
 */
@Repository
public interface UnderwriterRepository extends JpaRepository<Underwriter, Long> {

    Optional<Underwriter> findByEmail(String email);

    List<Underwriter> findByDepartment(String department);
}

