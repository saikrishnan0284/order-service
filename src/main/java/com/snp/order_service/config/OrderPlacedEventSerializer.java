package com.snp.order_service.config;

import java.util.Map;

import org.apache.kafka.common.serialization.Serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snp.order_service.event.OrderPlacedEvent;

public class OrderPlacedEventSerializer implements Serializer<OrderPlacedEvent> {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public void configure(Map<String, ?> configs, boolean isKey) {
		// Configuration code can go here
	}

	@Override
	public byte[] serialize(String topic, OrderPlacedEvent event) {
		try {
			return objectMapper.writeValueAsBytes(event);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void close() {
		// Cleanup resources if necessary
	}

}