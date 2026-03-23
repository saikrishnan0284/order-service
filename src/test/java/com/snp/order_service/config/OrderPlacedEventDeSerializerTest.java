package com.snp.order_service.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.apache.kafka.common.errors.SerializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snp.order_service.event.OrderPlacedEvent;

class OrderPlacedEventDeSerializerTest {

	private OrderPlacedEventDeSerializer deserializer;

	@Mock
	private ObjectMapper objectMapper;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		deserializer = new OrderPlacedEventDeSerializer();
		// Inject the mocked ObjectMapper using reflection
		try {
			java.lang.reflect.Field field = OrderPlacedEventDeSerializer.class.getDeclaredField("objectMapper");
			field.setAccessible(true);
			field.set(deserializer, objectMapper);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Test
	void testConfigureDoesNotThrow() {
		assertDoesNotThrow(() -> deserializer.configure(Map.of(), false));
	}

	@Test
	void testCloseDoesNotThrow() {
		assertDoesNotThrow(() -> deserializer.close());
	}

	@Test
	void testDeserializeWithNullData() {
		OrderPlacedEvent result = deserializer.deserialize("topic", null);
		assertNull(result, "Deserializing null data should return null");
	}

	@Test
	void testDeserializeWithValidData() throws Exception {
		String json = "{\"orderNumber\":\"12345\",\"email\":\"test@example.com\",\"firstName\":\"John\",\"lastName\":\"Doe\"}";
		byte[] data = json.getBytes("UTF-8");

		OrderPlacedEvent mockEvent = new OrderPlacedEvent();
		mockEvent.setOrderNumber("12345");
		mockEvent.setEmail("test@example.com");
		mockEvent.setFirstName("John");
		mockEvent.setLastName("Doe");

		when(objectMapper.readValue(any(String.class), eq(OrderPlacedEvent.class))).thenReturn(mockEvent);

		OrderPlacedEvent result = deserializer.deserialize("topic", data);

		assertNotNull(result);
		assertEquals("12345", result.getOrderNumber());
		assertEquals("test@example.com", result.getEmail());
		assertEquals("John", result.getFirstName());
		assertEquals("Doe", result.getLastName());
	}

	@Test
	void testDeserializeThrowsSerializationException() throws Exception {
		byte[] invalidData = "invalid json".getBytes("UTF-8");

		when(objectMapper.readValue(any(String.class), eq(OrderPlacedEvent.class)))
				.thenThrow(new RuntimeException("Parsing failed"));

		SerializationException exception = assertThrows(SerializationException.class,
				() -> deserializer.deserialize("topic", invalidData));

		assertEquals("Error when deserializing byte[] to MessageDto", exception.getMessage());
	}
}