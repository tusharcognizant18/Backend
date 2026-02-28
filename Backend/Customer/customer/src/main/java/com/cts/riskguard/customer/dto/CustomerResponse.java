package com.cts.riskguard.customer.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CustomerResponse {
	Long id;
	String phone;
	LocalDate dob;
	String address;
	String city;
	String state;
	String zipCode;
	LocalDateTime createdAt;
}
