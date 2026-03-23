package com.snp.order_service.exception;

public class OutOfStockException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public OutOfStockException(String message) {

		super(message);
	}
}
