package com.cts.riskguard.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.riskguard.customer.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}



