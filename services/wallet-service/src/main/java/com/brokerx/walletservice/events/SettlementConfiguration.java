package com.brokerx.walletservice.events;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "brokerx.events.enabled", havingValue = "true")
class SettlementConfiguration {
  @Bean
  DefaultErrorHandler retrySettlement() {
    // Never acknowledge an unprocessed settlement after a database outage.
    return new DefaultErrorHandler(new FixedBackOff(2000L, FixedBackOff.UNLIMITED_ATTEMPTS));
  }
}
