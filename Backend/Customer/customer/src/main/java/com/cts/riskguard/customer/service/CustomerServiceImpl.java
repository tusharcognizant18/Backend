package com.cts.riskguard.customer.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.riskguard.customer.dto.CustomerDTO;
import com.cts.riskguard.customer.dto.CustomerResponse;
import com.cts.riskguard.customer.entity.Customer;
import com.cts.riskguard.customer.exception.BadRequestException;
import com.cts.riskguard.customer.exception.ResourceNotFoundException;
import com.cts.riskguard.customer.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

	private final CustomerRepository customerRepository;

	@Override
	public CustomerResponse createCustomer(CustomerDTO dto) {
		if (dto.getId() == null) {
			throw new BadRequestException("Auth user ID is required to create a customer profile");
		}

		// If customer profile already exists, just return it
		return customerRepository.findById(dto.getId())
				.map(CustomerServiceImpl::toResponse)
				.orElseGet(() -> {
					Customer customer = Customer.builder()
							.id(dto.getId())      // Auth user's ID — NOT auto-generated
							.phone(dto.getPhone())
							.dob(dto.getDob())
							.address(dto.getAddress())
							.city(dto.getCity())
							.state(dto.getState())
							.zipCode(dto.getZipCode())
							.build();

					Customer saved = customerRepository.save(customer);
					return toResponse(saved);
				});
	}

	@Override
	public CustomerResponse updateProfile(Long id, CustomerDTO dto) {
		// Upsert: if customer profile doesn't exist yet, create it with the Auth ID
		Customer customer = customerRepository.findById(id)
				.orElseGet(() -> customerRepository.save(Customer.builder().id(id).build()));

		if (dto.getPhone() != null) {
			customer.setPhone(dto.getPhone());
		}

		if (dto.getDob() != null) {
			customer.setDob(dto.getDob());
		}

		if (dto.getAddress() != null) {
			customer.setAddress(dto.getAddress());
		}

		if (dto.getCity() != null) {
			customer.setCity(dto.getCity());
		}

		if (dto.getState() != null) {
			customer.setState(dto.getState());
		}

		if (dto.getZipCode() != null) {
			customer.setZipCode(dto.getZipCode());
		}

		Customer saved = customerRepository.saveAndFlush(customer);
		return toResponse(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public CustomerResponse getCustomerById(Long id) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
		return toResponse(customer);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CustomerResponse> getAllCustomers() {
		return customerRepository.findAll().stream()
				.map(CustomerServiceImpl::toResponse)
				.toList();
	}

	private static CustomerResponse toResponse(Customer c) {
		return CustomerResponse.builder()
				.id(c.getId())
				.phone(c.getPhone())
				.dob(c.getDob())
				.address(c.getAddress())
				.city(c.getCity())
				.state(c.getState())
				.zipCode(c.getZipCode())
				.createdAt(c.getCreatedAt())
				.build();
	}
}

