package com.snp.order_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import com.snp.order_service.client.InventoryClient;

@Configuration
public class WebClientConfig {

	@Value("${inventory.url}")
	private String inventoryUrl;

	@Bean
	@Primary
	public WebClient webClient() {
		System.out.println("****** WebClient ClassConfig");
		return WebClient.builder().baseUrl(inventoryUrl).build();
	}

	@Bean
	public InventoryClient productClient(WebClient webclient) {
		System.out.println("*** WebClientConfig : InventoryClient");
		var webClientAdapter = WebClientAdapter.create(webclient);
		HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(webClientAdapter).build();
		return factory.createClient(InventoryClient.class);
	}

}
