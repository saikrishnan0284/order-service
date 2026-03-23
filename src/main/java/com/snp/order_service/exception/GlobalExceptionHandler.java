package com.snp.order_service.exception;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(InventoryServiceUnavailableException.class)
	public ResponseEntity<ErrorResponse> handleResourceNotFoundException(InventoryServiceUnavailableException ex,
			WebRequest request) {

		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Resource Not Found",
				ex.getMessage(), request.getDescription(false).replace("uri=", ""), LocalDateTime.now());

		return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(OutOfStockException.class)
	public ResponseEntity<ErrorResponse> handleOutOfStockException(OutOfStockException ex, WebRequest request) {

		log.error("Stocks Unaviable for the request product", ex);

		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.CONFLICT.value(), "Out OF Stocks",
				"Runnign Out Of Stocks Exception", request.getDescription(false).replace("uri=", ""),
				LocalDateTime.now());

		return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {

		log.error("Unexpected error occurred", ex);

		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
				"Internal Server Error", "An unexpected error occurred",
				request.getDescription(false).replace("uri=", ""), LocalDateTime.now());

		return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(ServiceUnavailableException.class)
	public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ServiceUnavailableException ex,
			WebRequest request) {

		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.SERVICE_UNAVAILABLE.value(), "Service UnAvailable",
				ex.getMessage(), request.getDescription(false).replace("uri=", ""), LocalDateTime.now());

		return new ResponseEntity<>(errorResponse, HttpStatus.SERVICE_UNAVAILABLE);
	}

}
