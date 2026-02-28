package com.cts.riskguard.customer.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.riskguard.customer.client.AuthServiceClient;
import com.cts.riskguard.customer.dto.CustomerDTO;
import com.cts.riskguard.customer.dto.CustomerResponse;
import com.cts.riskguard.customer.service.CustomerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

	private final CustomerService customerService;
	private final AuthServiceClient authServiceClient;

	@GetMapping("/health")
	public String health() {
		return "OK";
	}

	@GetMapping
	public List<CustomerResponse> getAllCustomers() {
		return customerService.getAllCustomers();
	}

	/**
	 * Get merged profile: Auth data (name, email) + Customer data (phone, dob, address).
	 * This is the main endpoint the frontend uses for the customer profile page.
	 */
	@GetMapping("/profile/{id}")
	public ResponseEntity<Map<String, Object>> getProfile(@PathVariable Long id) {
		// Get customer-specific data (phone, dob, address)
		CustomerResponse customer;
		try {
			customer = customerService.getCustomerById(id);
		} catch (Exception e) {
			customer = null;
		}

		// Get Auth user data (name, email) via Feign
		Map<String, Object> authUser = null;
		try {
			authUser = authServiceClient.getUserById(id);
		} catch (Exception e) {
			// Auth service not available — return what we have
		}

		// Merge Auth + Customer data
		Map<String, Object> profile = new HashMap<>();
		profile.put("id", id);

		if (authUser != null) {
			profile.put("name", authUser.get("name"));
			profile.put("email", authUser.get("email"));
			profile.put("role", authUser.get("role"));
		}

		if (customer != null) {
			profile.put("phone", customer.getPhone());
			profile.put("dob", customer.getDob());
			profile.put("address", customer.getAddress());
			profile.put("city", customer.getCity());
			profile.put("state", customer.getState());
			profile.put("zipCode", customer.getZipCode());
			profile.put("createdAt", customer.getCreatedAt());
		}

		return ResponseEntity.ok(profile);
	}

	@GetMapping("/{id}")
	public CustomerResponse getCustomerById(@PathVariable Long id) {
		return customerService.getCustomerById(id);
	}

	@PostMapping
	public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerDTO dto) {
		CustomerResponse created = customerService.createCustomer(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PutMapping("/{id}")
	public CustomerResponse updateProfile(@PathVariable Long id, @RequestBody CustomerDTO dto) {
		return customerService.updateProfile(id, dto);
	}
}
