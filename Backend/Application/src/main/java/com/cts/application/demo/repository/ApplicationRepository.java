package com.cts.application.demo.repository;

import com.cts.application.demo.model.Application;
import com.cts.application.demo.model.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long>, JpaSpecificationExecutor<Application> {
    List<Application> findByCustomerId(Long customerId);
    List<Application> findByStatus(ApplicationStatus status);
    List<Application> findByInsuranceType(String insuranceType);
    List<Application> findByProductType(String productType);
    Page<Application> findAll(Pageable pageable);
    List<Application> findByCustomerIdAndInsuranceType(Long customerId, String insuranceType);
    Page<Application> findByCustomerIdAndInsuranceType(Long customerId, String insuranceType, Pageable pageable);
    Page<Application> findByCustomerId(Long customerId, Pageable pageable);
    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);
}

