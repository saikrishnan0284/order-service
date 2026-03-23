package com.snp.order_service.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@SpringBootTest(classes = KafkaProducerConfig.class)
class KafkaProducerConfigTest {

	@Autowired
	private ApplicationContext context;

	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;

	@Autowired
	private ProducerFactory<String, String> producerFactory;

	@Test
	void kafkaTemplateBean_shouldBeCreated() {
		assertNotNull(kafkaTemplate, "KafkaTemplate bean should not be null");
		assertEquals(KafkaTemplate.class, kafkaTemplate.getClass(), "KafkaTemplate type mismatch");
	}

	@Test
	void producerFactoryBean_shouldBeCreatedWithCorrectConfigs() {

		assertNotNull(producerFactory, "ProducerFactory bean should not be null");

		// Check underlying configs
		Map<String, Object> configs = producerFactory.getConfigurationProperties();

		assertEquals("localhost:9092", configs.get(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG));
		assertEquals(StringSerializer.class.getName(), configs.get(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG));
		assertEquals(StringSerializer.class.getName(), configs.get(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG));
	}

	@Test
	void context_shouldContainKafkaTemplateAndProducerFactoryBeans() {
		assertTrue(context.containsBean("kafkaTemplate"), "KafkaTemplate bean missing in context");
		assertTrue(context.containsBean("producerFactory"), "ProducerFactory bean missing in context");
	}
}