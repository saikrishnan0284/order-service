package com.snp.order_service.config;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snp.order_service.event.OrderPlacedEvent;

class OrderPlacedEventSerializerTest {

	private OrderPlacedEventSerializer serializer;

	@Mock
	private ObjectMapper objectMapper;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		serializer = new OrderPlacedEventSerializer();

		// Inject mock ObjectMapper using reflection
		try {
			java.lang.reflect.Field field = OrderPlacedEventSerializer.class.getDeclaredField("objectMapper");
			field.setAccessible(true);
			field.set(serializer, objectMapper);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Test
	void testConfigureDoesNotThrow() {
		assertDoesNotThrow(() -> serializer.configure(Map.of(), false));
	}

	@Test
	void testCloseDoesNotThrow() {
		assertDoesNotThrow(() -> serializer.close());
	}

	@Test
	void testSerializeValidEvent() throws Exception {
		OrderPlacedEvent event = new OrderPlacedEvent();
		event.setOrderNumber("12345");
		event.setEmail("test@example.com");
		event.setFirstName("John");
		event.setLastName("Doe");

		byte[] expectedBytes = "mockBytes".getBytes();
		when(objectMapper.writeValueAsBytes(event)).thenReturn(expectedBytes);

		byte[] result = serializer.serialize("topic", event);

		assertNotNull(result);
		assertArrayEquals(expectedBytes, result);
		verify(objectMapper, times(1)).writeValueAsBytes(event);
	}

	@Test
	void testSerializeThrowsRuntimeException() throws Exception {
		OrderPlacedEvent event = new OrderPlacedEvent();
		when(objectMapper.writeValueAsBytes(event)).thenThrow(new RuntimeException("Serialization failed"));
		RuntimeException exception = assertThrows(RuntimeException.class, () -> serializer.serialize("topic", event));
		assertEquals("java.lang.RuntimeException: Serialization failed", exception.getMessage());
	}
}