package com.polarbookshop.configservice;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.config.environment.Environment;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class ConfigServiceApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void contextLoads() {
	}

	@Test
	@Disabled("You can enable this test if your config-repo is publicly available")
	void defaultConfigurationAvailable() {
		restTestClient
				.get()
				.uri("/application/default")
				.exchange()
				.expectStatus().isOk()
				.expectBody(Environment.class);
	}

}
