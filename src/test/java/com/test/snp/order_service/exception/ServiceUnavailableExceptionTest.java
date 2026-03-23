package com.test.snp.order_service.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snp.order_service.exception.ServiceUnavailableException;

class ServiceUnavailableExceptionTest {

	@Test
	void testConstructorWithMessageAndCause() {
		Throwable cause = new RuntimeException("Root cause");
		ServiceUnavailableException ex = new ServiceUnavailableException("Service unavailable", cause);

		assertNotNull(ex);
		assertEquals("Service unavailable", ex.getMessage());
		assertEquals(cause, ex.getCause());
	}
}
