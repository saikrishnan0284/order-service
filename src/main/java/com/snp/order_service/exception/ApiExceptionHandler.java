package com.snp.order_service.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

public class ApiExceptionHandler {

	@ExceptionHandler(OutOfStockException.class)
	@ResponseStatus(HttpStatus.CONFLICT) // 409
	public String handleOutOfStock(OutOfStockException ex) {
		return ex.getMessage();
	}

	@ExceptionHandler(ServiceUnavailableException.class)
	@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE) // 503
	public String handleServiceUnavailable(ServiceUnavailableException ex) {
		return ex.getMessage();
	}
}
