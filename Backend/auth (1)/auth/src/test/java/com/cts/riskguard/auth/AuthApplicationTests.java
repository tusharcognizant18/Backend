package com.cts.riskguard.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(properties = {
		"spring.mail.test-connection=false",
		// Avoid creating a ThreadPoolTaskExecutor with illegal pool sizes in tests
		"spring.task.execution.pool.core-size=1",
		"spring.task.execution.pool.max-size=1"
})
@TestPropertySource(properties = {
		"eureka.client.enabled=false"
})
class AuthApplicationTests {

	@Test
	void contextLoads() {
	}

}
