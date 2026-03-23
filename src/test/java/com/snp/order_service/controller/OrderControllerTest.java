package com.snp.order_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snp.order_service.client.service.OrderService;
import com.snp.order_service.dto.OrderRequest;
import com.snp.order_service.event.NotificationResponse;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private OrderService orderService;

	@Autowired
	private ObjectMapper objectMapper;

	private OrderRequest orderRequest;

	@BeforeEach
	void setUp() {
		OrderRequest.UserDetails userDetails = new OrderRequest.UserDetails("sai@test.com", "Sai", "Krishna");

		orderRequest = new OrderRequest(1L, UUID.randomUUID().toString(), "SKU123", new BigDecimal("100.00"), 2,
				userDetails);
	}

	@Test
	void placeOrder_shouldReturnCreatedResponse() throws Exception {

		NotificationResponse response = new NotificationResponse();
		response.setName(orderRequest.skuCode());
		response.setMessage("Order Placed Successfully");
		response.setOrderId(UUID.randomUUID().toString());

		when(orderService.placeOrderNew(any(OrderRequest.class))).thenReturn(response);

		mockMvc.perform(post("/api/order/new").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(orderRequest))).andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value(orderRequest.skuCode()))
				.andExpect(jsonPath("$.message").value("Order Placed Successfully"))
				.andExpect(jsonPath("$.orderId").isNotEmpty());
	}

	@Test
	void placeOrder_shouldPropagateException_fromService() throws Exception {

		when(orderService.placeOrderNew(any(OrderRequest.class)))
				.thenThrow(new IllegalArgumentException("Invalid order"));

		mockMvc.perform(post("/api/order/new").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(orderRequest))).andExpect(status().is5xxServerError());
	}
}
