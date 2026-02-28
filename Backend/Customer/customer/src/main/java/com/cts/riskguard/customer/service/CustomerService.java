package com.cts.riskguard.customer.service;

import com.cts.riskguard.customer.dto.CustomerDTO;
import com.cts.riskguard.customer.dto.CustomerResponse;

import java.util.List;

public interface CustomerService {
	CustomerResponse createCustomer(CustomerDTO dto);

	CustomerResponse updateProfile(Long id, CustomerDTO dto);

	CustomerResponse getCustomerById(Long id);


	List<CustomerResponse> getAllCustomers();
}
