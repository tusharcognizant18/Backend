package com.cts.policies.demo.repository;

import com.cts.policies.demo.entity.Policy;
import com.cts.policies.demo.entity.Policy.PolicyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, String> {
    List<Policy> findByCustomerId(Long customerId);

    List<Policy> findByStatus(PolicyStatus status);

    List<Policy> findByProductType(String productType);
    Optional<Policy> findByApplicationId(Long applicationId);

    List<Policy> findByCustomerIdAndStatus(Long customerId, PolicyStatus status);
}
