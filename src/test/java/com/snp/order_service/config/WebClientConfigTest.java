package com.snp.order_service.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.reactive.function.client.WebClient;

import com.snp.order_service.client.InventoryClient;

@SpringBootTest(classes = WebClientConfig.class)
@TestPropertySource(properties = { "inventory.url=http://localhost:8080" })
class WebClientConfigTest {

	@Autowired
	private ApplicationContext context;

	@Test
	void testWebClientBeanCreated() {
		WebClient webClient = context.getBean(WebClient.class);
		assertThat(webClient).isNotNull();
		assertThat(webClient.mutate().build()).isInstanceOf(WebClient.class);
	}

	@Test
	void testInventoryClientBeanCreated() {
		InventoryClient inventoryClient = context.getBean(InventoryClient.class);
		assertThat(inventoryClient).isNotNull();
	}
}