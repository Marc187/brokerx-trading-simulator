package com.brokerx.authservice.adapters.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
class HttpClientsConfig {

    @Bean
    WebClient walletWebClient() {
        return WebClient.builder()
                .baseUrl("http://api-gateway:8080/api/v1/")
                .build();
    }
}