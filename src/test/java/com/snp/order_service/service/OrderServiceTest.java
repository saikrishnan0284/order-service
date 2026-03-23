package com.snp.order_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import com.snp.order_service.client.service.InventoryService;
import com.snp.order_service.client.service.OrderService;
import com.snp.order_service.dto.OrderRequest;
import com.snp.order_service.dto.OrderRequest.UserDetails;
import com.snp.order_service.event.NotificationResponse;
import com.snp.order_service.exception.InventoryServiceUnavailableException;
import com.snp.order_service.exception.OutOfStockException;
import com.snp.order_service.exception.ServiceUnavailableException;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	private InventoryService inventoryService;

	@Mock
	private KafkaTemplate<String, String> kafkaTemplate;

	@InjectMocks
	private OrderService orderService;

	private OrderRequest orderRequest;

	@BeforeEach
	void setUp() {

		UserDetails userDetails = new UserDetails("Sai", "Krishna", "sai@test.com");

		orderRequest = new OrderRequest(2L, UUID.randomUUID().toString(), "SKU123", new BigDecimal("100.00"), 2,
				userDetails);
	}

	@Test
	void placeOrderNew_shouldPlaceOrderSuccessfully() {

		when(inventoryService.isInStock(anyString(), anyInt())).thenReturn(true);

		NotificationResponse response = orderService.placeOrderNew(orderRequest);

		assertNotNull(response);
		assertEquals("Order Placed Successfully", response.getMessage());
		assertEquals("SKU123", response.getName());

		verify(inventoryService, times(1)).isInStock(anyString(), eq(orderRequest.quantity()));

		verify(kafkaTemplate, times(1)).send(eq("order-placed"), anyString());
	}

	@Test
	void placeOrderNew_shouldThrowException_whenRequestIsNull() {

		assertThrows(IllegalArgumentException.class, () -> orderService.placeOrderNew(null));
	}

	@Test
	void placeOrderNew_shouldThrowException_whenSkuCodeMissing() {

		OrderRequest invalidRequest = new OrderRequest(3L, UUID.randomUUID().toString(), "", // Missing SKU
				new BigDecimal("100"), // price
				2, // quantity
				orderRequest.userDetails() // reuse valid userDetails
		);

		assertThrows(IllegalArgumentException.class, () -> orderService.placeOrderNew(invalidRequest));
	}

	@Test
	void placeOrderNew_shouldThrowOutOfStockException_whenInventoryReturnsFalse() {

		when(inventoryService.isInStock(anyString(), anyInt())).thenReturn(false);

		assertThrows(OutOfStockException.class, () -> orderService.placeOrderNew(orderRequest));

		verify(kafkaTemplate, never()).send(anyString(), anyString());
	}

	@Test
	void placeOrderNew_shouldThrowServiceUnavailable_whenInventoryServiceUnavailable() {

		when(inventoryService.isInStock(anyString(), anyInt()))
				.thenThrow(new InventoryServiceUnavailableException("Inventory down", new RuntimeException()));

		assertThrows(ServiceUnavailableException.class, () -> orderService.placeOrderNew(orderRequest));

		verify(kafkaTemplate, never()).send(anyString(), anyString());
	}

	@Test
	void placeOrderNew_shouldPropagateUnexpectedException() {

		when(inventoryService.isInStock(anyString(), anyInt())).thenThrow(new RuntimeException("Unexpected error"));

		RuntimeException exception = assertThrows(RuntimeException.class,
				() -> orderService.placeOrderNew(orderRequest));

		assertEquals("Unexpected error", exception.getMessage());
	}
}