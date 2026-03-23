package com.snp.order_service.config;

import java.util.Map;

import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Deserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.snp.order_service.event.OrderPlacedEvent;

public class OrderPlacedEventDeSerializer implements Deserializer<OrderPlacedEvent> {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public void configure(Map<String, ?> configs, boolean isKey) {
		// Configuration code can go here
	}

	@Override
	public OrderPlacedEvent deserialize(String topic, byte[] data) {
		try {
			if (data == null) {
				System.out.println("Null received at deserializing");
				return null;
			}
			return objectMapper.readValue(new String(data, "UTF-8"), OrderPlacedEvent.class);
		} catch (Exception e) {
			throw new SerializationException("Error when deserializing byte[] to MessageDto");
		}
	}

	@Override
	public void close() {
		// Cleanup resources if necessary
	}

}