package com.snp.order_service.exception;

public class ServiceUnavailableException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public ServiceUnavailableException(String message, Throwable cause) {
		super(message, cause);
	}
}
