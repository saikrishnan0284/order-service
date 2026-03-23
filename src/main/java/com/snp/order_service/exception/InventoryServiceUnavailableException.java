package com.snp.order_service.exception;

public class InventoryServiceUnavailableException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public InventoryServiceUnavailableException(String message, Throwable throwable) {
		super(message, throwable);
	}
}
