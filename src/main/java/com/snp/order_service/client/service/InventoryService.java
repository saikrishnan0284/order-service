package com.snp.order_service.client.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.snp.order_service.client.InventoryClient;
import com.snp.order_service.exception.InventoryServiceUnavailableException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Service
public class InventoryService {
	private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

	@Autowired
	private InventoryClient inventoryClient;

	@CircuitBreaker(name = "inventory", fallbackMethod = "inventoryServiceUnavailable")
	@Retry(name = "inventory")
	public boolean isInStock(String skuCode, Integer quantity) {
		return inventoryClient.isInStock(skuCode, quantity);
	}

	public boolean inventoryServiceUnavailable(String skuCode, Integer quantity, Throwable throwable) {
		log.info("Cannot get inventory for skuCode {} failure reason: {}", skuCode, throwable.getMessage());
		throw new InventoryServiceUnavailableException("Inventory service unavailable while checking SKU: " + skuCode,
				throwable);
	}

}
