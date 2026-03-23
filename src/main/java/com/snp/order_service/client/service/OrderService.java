package com.snp.order_service.client.service;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.snp.order_service.dto.OrderRequest;
import com.snp.order_service.event.NotificationResponse;
import com.snp.order_service.event.OrderPlacedEvent;
import com.snp.order_service.exception.InventoryServiceUnavailableException;
import com.snp.order_service.exception.OutOfStockException;
import com.snp.order_service.exception.ServiceUnavailableException;
import com.snp.order_service.model.Order;

@Service
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);

	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;
	// private KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

	private void validate(OrderRequest req) {
		if (req == null)
			throw new IllegalArgumentException("OrderRequest cannot be null");
		if (req.skuCode() == null || req.skuCode().isBlank()) {
			throw new IllegalArgumentException("skuCode is required");
		}
		if (req.quantity() == null || req.quantity() <= 0) {
			throw new IllegalArgumentException("quantity must be > 0");
		}
		if (req.price() == null || req.price().signum() <= 0) {
			throw new IllegalArgumentException("price must be > 0");
		}
	}

	public boolean inventoryServiceUnavailable(String skuCode, Integer quantity, Throwable throwable) {
		log.info("Cannot get inventory for skuCode {} failure reason: {}", skuCode, throwable.getMessage());
		throw new InventoryServiceUnavailableException("Inventory service unavailable while checking SKU: " + skuCode,
				throwable);
	}

	public NotificationResponse placeOrderNew(OrderRequest orderRequest) {
		validate(orderRequest);

		final String id = orderRequest.id().toString();
		final String sku = orderRequest.skuCode();
		final Integer qty = orderRequest.quantity();

		boolean inStock;
		try {
			inStock = inventoryService.isInStock(id, qty);
		} catch (InventoryServiceUnavailableException e) {
			log.warn("Inventory service unavailable for sku={} qty={}. Cause: {}", sku, qty, e.toString());
			throw new ServiceUnavailableException("Inventory service not available. Please retry later.", e);
		} catch (Exception e) {
			// Any other unexpected exceptions
			log.error("Unexpected error while checking inventory for sku={} qty={}", sku, qty, e);
			throw e;
		}

		if (!inStock) {
			// Business failure path
			throw new OutOfStockException("SKU " + sku + " is currently out of stock.");
		}

		// Map & persist
		Order order = new Order();
		order.setOrderNumber(UUID.randomUUID().toString());
		order.setPrice(orderRequest.price());
		order.setSkuCode(sku);
		order.setQuantity(qty);

		// send the message to kafka topic
		OrderPlacedEvent orderPlacedEvent = new OrderPlacedEvent();
		orderPlacedEvent.setOrderNumber(order.getOrderNumber());
		orderPlacedEvent.setEmail(orderRequest.userDetails().email());
		// orderPlacedEvent.setEmail("saikrishna_tallapally@epam.com");
		orderPlacedEvent.setFirstName(orderRequest.userDetails().firstName());
		orderPlacedEvent.setLastName(orderRequest.userDetails().lastName());

		log.info("Start - Sending OrderPlacedEvent {} to Kafka topic order-placed", orderPlacedEvent);
		kafkaTemplate.send("order-placed", orderPlacedEvent.toString());
		log.info("End - Sending OrderPlacedEvent {} to Kafka topic order-placed", orderPlacedEvent);

		log.info("Order placed. orderNumber={}, sku={}, qty={}", order.getOrderNumber(), sku, qty);

		NotificationResponse response = new NotificationResponse();
		try {
			response.setName(order.getSkuCode());
			response.setMessage("Order Placed Successfully");
			response.setOrderId(order.getOrderNumber());
			return response;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return response;

		// return order.getOrderNumber();
	}

}
