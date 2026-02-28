package com.cts.riskguard.auth;

import com.cts.riskguard.auth.user.RiskGuardUserRepository;
import com.cts.riskguard.auth.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
		"eureka.client.enabled=false",
		// Prevent tests from trying to connect to real SMTP
		"spring.mail.test-connection=false",
		"spring.datasource.url=jdbc:mysql://localhost:3306/riskguard?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",
		"spring.datasource.username=root",
		"spring.datasource.password=Tushar@1234",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"auth.jwt.secret=01234567890123456789012345678901"
})
class AuthFlowTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	RiskGuardUserRepository users;

	@Test
	void register_then_login_then_me() throws Exception {
		// register
		mvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"alice\",\"email\":\"alice@example.com\",\"password\":\"Password123!\",\"role\":\"CUSTOMER\",\"phone\":\"9999999999\",\"dob\":\"2000-01-01\"}"))
				.andExpect(status().isOk());

		// OTP is now stored hashed in a separate table, so tests can't fetch raw OTP.
		// For this integration test, we simulate a verified account by enabling the user directly.
		User user = users.findByEmail("alice@example.com").orElseThrow();
		user.setIsEnabled(true);
		users.save(user);

		// login
		MvcResult login = mvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"alice@example.com\",\"password\":\"Password123!\"}"))
				.andExpect(status().isOk())
				.andReturn();

		String body = login.getResponse().getContentAsString();
		String token = body.replaceAll("(?s).*\\\"token\\\"\\s*:\\s*\\\"([^\\\"]+)\\\".*", "$1");

		// me
		mvc.perform(get("/auth/me")
				.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").isNotEmpty());
	}
}
