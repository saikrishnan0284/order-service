package com.test.snp.order_service.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.snp.order_service.exception.InventoryServiceUnavailableException;

class InventoryServiceUnavailableExceptionTest {

	@Test
	void testConstructorWithMessageAndCause() {
		Throwable cause = new RuntimeException("Root cause");
		InventoryServiceUnavailableException ex = new InventoryServiceUnavailableException(
				"Inventory service unavailable", cause);

		assertNotNull(ex);
		assertEquals("Inventory service unavailable", ex.getMessage());
		assertEquals(cause, ex.getCause());
	}
}