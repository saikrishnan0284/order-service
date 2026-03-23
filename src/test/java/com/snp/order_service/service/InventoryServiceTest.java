package com.snp.order_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.snp.order_service.client.InventoryClient;
import com.snp.order_service.client.service.InventoryService;
import com.snp.order_service.exception.InventoryServiceUnavailableException;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

	@Mock
	private InventoryClient inventoryClient;

	@InjectMocks
	private InventoryService inventoryService;

	private String skuCode;
	private Integer quantity;

	@BeforeEach
	void setUp() {
		skuCode = "SKU123";
		quantity = 5;
	}

	@Test
	void isInStock_shouldReturnTrue_whenProductAvailable() {

		when(inventoryClient.isInStock(skuCode, quantity)).thenReturn(true);

		boolean result = inventoryService.isInStock(skuCode, quantity);

		assertTrue(result);
		verify(inventoryClient, times(1)).isInStock(skuCode, quantity);
	}

	@Test
	void isInStock_shouldReturnFalse_whenProductNotAvailable() {

		when(inventoryClient.isInStock(skuCode, quantity)).thenReturn(false);

		boolean result = inventoryService.isInStock(skuCode, quantity);

		assertFalse(result);
		verify(inventoryClient, times(1)).isInStock(skuCode, quantity);
	}

	@Test
	void isInStock_shouldThrowException_whenClientFails() {

		when(inventoryClient.isInStock(skuCode, quantity)).thenThrow(new RuntimeException("Inventory service failure"));

		RuntimeException exception = assertThrows(RuntimeException.class,
				() -> inventoryService.isInStock(skuCode, quantity));

		assertEquals("Inventory service failure", exception.getMessage());
	}

	@Test
	void inventoryServiceUnavailable_shouldThrowInventoryServiceUnavailableException() {

		Throwable cause = new RuntimeException("Service down");

		InventoryServiceUnavailableException exception = assertThrows(InventoryServiceUnavailableException.class,
				() -> inventoryService.inventoryServiceUnavailable(skuCode, quantity, cause));

		assertTrue(exception.getMessage().contains("Inventory service unavailable while checking SKU: " + skuCode));

		assertEquals(cause, exception.getCause());
	}
}