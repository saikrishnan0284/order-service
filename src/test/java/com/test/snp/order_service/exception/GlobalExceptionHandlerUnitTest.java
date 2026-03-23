package com.test.snp.order_service.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import com.snp.order_service.exception.ErrorResponse;
import com.snp.order_service.exception.GlobalExceptionHandler;
import com.snp.order_service.exception.InventoryServiceUnavailableException;
import com.snp.order_service.exception.OutOfStockException;
import com.snp.order_service.exception.ServiceUnavailableException;

public class GlobalExceptionHandlerUnitTest {

	private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
	private Throwable throwable = new Throwable();

	@Test
	@DisplayName("InventoryServiceUnavailableException -> 404 NOT_FOUND payload")
	void handleInventoryServiceUnavailable_returns404() {
		// Arrange
		String path = "/api/inventory/sku/ABC";
		String msg = "Inventory not found";
		WebRequest request = webRequestFor(path);

		InventoryServiceUnavailableException ex = new InventoryServiceUnavailableException(msg, throwable);

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleResourceNotFoundException(ex, request);

		// Assert
		assertThat(response.getStatusCode().value()).isEqualTo(404);
		ErrorResponse body = response.getBody();
		assertThat(body).isNotNull();
		assertThat(body.getStatus()).isEqualTo(404);
		assertThat(body.getError()).isEqualTo("Resource Not Found");
		assertThat(body.getMessage()).isEqualTo(msg);
		assertThat(body.getPath()).isEqualTo(path);
		assertThat(body.getTimestamp()).isNotNull();
	}

	@Test
	@DisplayName("OutOfStockException -> 409 CONFLICT payload")
	void handleOutOfStock_returns409() {
		// Arrange
		String path = "/api/orders";
		WebRequest request = webRequestFor(path);
		OutOfStockException ex = new OutOfStockException("Insufficient stock");

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleOutOfStockException(ex, request);

		// Assert
		assertThat(response.getStatusCode().value()).isEqualTo(409);
		ErrorResponse body = response.getBody();
		assertThat(body).isNotNull();
		assertThat(body.getStatus()).isEqualTo(409);
		assertThat(body.getError()).isEqualTo("Out OF Stocks");
		assertThat(body.getMessage()).isEqualTo("Runnign Out Of Stocks Exception");
		assertThat(body.getPath()).isEqualTo(path);
		assertThat(body.getTimestamp()).isNotNull();
	}

	@Test
	@DisplayName("Generic Exception -> 500 INTERNAL_SERVER_ERROR payload")
	void handleGlobalException_returns500() {
		// Arrange
		String path = "/api/something";
		WebRequest request = webRequestFor(path);
		Exception ex = new Exception("Unexpected boom");

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleGlobalException(ex, request);

		// Assert
		assertThat(response.getStatusCode().value()).isEqualTo(500);
		ErrorResponse body = response.getBody();
		assertThat(body).isNotNull();
		assertThat(body.getStatus()).isEqualTo(500);
		assertThat(body.getError()).isEqualTo("Internal Server Error");
		assertThat(body.getMessage()).isEqualTo("An unexpected error occurred");
		assertThat(body.getPath()).isEqualTo(path);
		assertThat(body.getTimestamp()).isNotNull();
	}

	@Test
	@DisplayName("ServiceUnavailableException -> 503 SERVICE_UNAVAILABLE payload")
	void handleServiceUnavailable_returns503() {
		// Arrange
		String path = "/api/notify";
		String msg = "Notification service down";
		WebRequest request = webRequestFor(path);
		ServiceUnavailableException ex = new ServiceUnavailableException(msg, throwable);

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleResourceNotFoundException(ex, request);

		// Assert
		assertThat(response.getStatusCode().value()).isEqualTo(503);
		ErrorResponse body = response.getBody();
		assertThat(body).isNotNull();
		assertThat(body.getStatus()).isEqualTo(503);
		assertThat(body.getError()).isEqualTo("Service UnAvailable");
		assertThat(body.getMessage()).isEqualTo(msg);
		assertThat(body.getPath()).isEqualTo(path);
		assertThat(body.getTimestamp()).isNotNull();
	}

	// Helper to craft a WebRequest with a request URI so that
	// request.getDescription(false) yields "uri=<path>"
	private static WebRequest webRequestFor(String path) {
		MockHttpServletRequest servletRequest = new MockHttpServletRequest();
		servletRequest.setRequestURI(path);
		return new ServletWebRequest(servletRequest);
	}

}
