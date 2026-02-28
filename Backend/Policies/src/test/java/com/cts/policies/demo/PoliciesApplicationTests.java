package com.cts.policies.demo;

import com.cts.policies.demo.dto.CreatePolicyRequest;
import com.cts.policies.demo.dto.PolicyRenewalDatesResponse;
import com.cts.policies.demo.entity.Policy;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PoliciesApplicationTests {

	@Autowired MockMvc mockMvc;
	@Autowired ObjectMapper objectMapper;

	@Test
	void postCreatesPolicyWithGeneratedIdAndActiveStatus() throws Exception {
		CreatePolicyRequest req = new CreatePolicyRequest(
				201L,
				9001L,
				"health",
				"health",
				"basic",
				100000.0,
				null,
				1000.0,
				1.2,
				1.1,
				55,
				LocalDate.of(2026, 1, 1),
				LocalDate.of(2027, 1, 1),
				null,
				null,
				null,
				null,
				"[\"test exclusion\"]"
		);

		String json = objectMapper.writeValueAsString(req);

		String response = mockMvc.perform(post("/api/policies")
						.contentType(MediaType.APPLICATION_JSON)
						.content(json))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.status").value("active"))
				.andReturn().getResponse().getContentAsString();

		Policy created = objectMapper.readValue(response, Policy.class);
		assertThat(created.getId()).startsWith("POL-9001-");
		assertThat(created.getPremium()).isGreaterThan(0.0);
	}

	@Test
	void getPolicyByIdReturnsCreatedPolicy() throws Exception {
		CreatePolicyRequest req = new CreatePolicyRequest(
				203L,
				9003L,
				"life",
				"life",
				"standard",
				500000.0,
				null,
				1500.0,
				1.0,
				1.0,
				60,
				LocalDate.of(2026, 3, 1),
				LocalDate.of(2027, 3, 1),
				null,
				null,
				"UNDERWRITING_SYSTEM",
				true,
				"[\"test exclusion\"]"
		);

		String createResp = mockMvc.perform(post("/api/policies")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		Policy created = objectMapper.readValue(createResp, Policy.class);

		mockMvc.perform(get("/api/policies/{id}", created.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(created.getId()))
				.andExpect(jsonPath("$.customerId").value(9003));
	}

	@Test
	void getRenewalDatesReturnsOnlyDates() throws Exception {
		CreatePolicyRequest req = new CreatePolicyRequest(
				204L,
				9004L,
				"health",
				"health",
				"standard",
				100000.0,
				null,
				2000.0,
				1.0,
				1.0,
				50,
				LocalDate.of(2026, 4, 1),
				LocalDate.of(2027, 4, 1),
				LocalDate.of(2028, 4, 1),
				null,
				"UNDERWRITING_SYSTEM",
				true,
				"[\"test exclusion\"]"
		);

		String createResp = mockMvc.perform(post("/api/policies")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		Policy created = objectMapper.readValue(createResp, Policy.class);

		String response = mockMvc.perform(get("/api/policies/{id}/renewal-dates", created.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.policyId").value(created.getId()))
				.andExpect(jsonPath("$.status").value("active"))
				.andExpect(jsonPath("$.productType").value("health"))
				.andExpect(jsonPath("$.insuranceType").value("health"))
				.andExpect(jsonPath("$.startDate").value("2026-04-01"))
				.andExpect(jsonPath("$.endDate").value("2027-04-01"))
				.andExpect(jsonPath("$.renewalDate").value("2028-04-01"))
				.andReturn().getResponse().getContentAsString();

		PolicyRenewalDatesResponse dto = objectMapper.readValue(response, PolicyRenewalDatesResponse.class);
		assertThat(dto.policyId()).isEqualTo(created.getId());
		assertThat(dto.status()).isEqualTo("active");
		assertThat(dto.productType()).isEqualTo("health");
		assertThat(dto.insuranceType()).isEqualTo("health");
	}
}
