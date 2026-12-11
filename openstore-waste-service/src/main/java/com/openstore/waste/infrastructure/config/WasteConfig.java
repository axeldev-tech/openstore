package com.openstore.waste.infrastructure.config;

import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.openstore.commons.web.RestClientFactory;

@Configuration
public class WasteConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public RestClient catalogRestClient(@Value("${openstore.clients.catalog.url}") String url,
                                        @Value("${openstore.clients.connect-timeout}") Duration connectTimeout,
                                        @Value("${openstore.clients.read-timeout}") Duration readTimeout) {
        return RestClientFactory.create(url, connectTimeout, readTimeout);
    }

    @Bean
    public RestClient inventoryRestClient(@Value("${openstore.clients.inventory.url}") String url,
                                          @Value("${openstore.clients.connect-timeout}") Duration connectTimeout,
                                          @Value("${openstore.clients.read-timeout}") Duration readTimeout) {
        return RestClientFactory.create(url, connectTimeout, readTimeout);
    }
}
