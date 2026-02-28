package com.cts.riskguard.customer.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class CustomerDTO {
	// Auth user ID — required on create, ignored on update
	private Long id;

	private String phone;
	private LocalDate dob;
	private String address;
	private String city;
	private String state;
	private String zipCode;
}
