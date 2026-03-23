package com.test.snp.order_service.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snp.order_service.exception.ApiExceptionHandler;
import com.snp.order_service.exception.OutOfStockException;
import com.snp.order_service.exception.ServiceUnavailableException;

class ApiExceptionHandlerTest {

	private ApiExceptionHandler exceptionHandler;

	@BeforeEach
	void setUp() {
		exceptionHandler = new ApiExceptionHandler();
	}

	@Test
	void testHandleOutOfStock() {
		OutOfStockException ex = new OutOfStockException("Item is out of stock");

		String response = exceptionHandler.handleOutOfStock(ex);

		assertEquals("Item is out of stock", response);
		// Status is defined by @ResponseStatus, not returned by method
	}

	@Test
	void testHandleServiceUnavailable() {
		Throwable cause = new RuntimeException("Root cause");
		ServiceUnavailableException ex = new ServiceUnavailableException("Service temporarily unavailable", cause);

		String response = exceptionHandler.handleServiceUnavailable(ex);

		assertEquals("Service temporarily unavailable", response);
	}
}