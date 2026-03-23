package com.snp.order_service.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;

@Configuration
@EnableRetry
public class RetryLoggingConfig {

	private static final Logger log = LoggerFactory.getLogger(RetryLoggingConfig.class);

	public RetryLoggingConfig(RetryRegistry retryRegistry) {

		Retry retry = retryRegistry.retry("myRetry");

		retry.getEventPublisher()
				.onRetry(
						event -> log.warn("Retry attempt {} for {}", event.getNumberOfRetryAttempts(), event.getName()))
				.onSuccess(event -> log.info("Success after {} retries for {}", event.getNumberOfRetryAttempts(),
						event.getName()))
				.onError(event -> log.error("Failed after {} retries for {}", event.getNumberOfRetryAttempts(),
						event.getName()));
	}
}
