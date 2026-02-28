package com.cts.riskguard.customer;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Disabled by default: requires MySQL (customerdb) and JWT decoder configuration")
class CustomerApplicationTests {

	@Test
	void contextLoads() {
		// enable when an integration-test environment is available
	}
}
