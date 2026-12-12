package com.openstore.indicators.infrastructure.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.openstore.commons.web.RestClientFactory;

@Configuration
public class IndicatorsConfig {

    @Bean
    public RestClient wasteRestClient(@Value("${openstore.clients.waste.url}") String url,
                                      @Value("${openstore.clients.connect-timeout}") Duration connectTimeout,
                                      @Value("${openstore.clients.read-timeout}") Duration readTimeout) {
        return RestClientFactory.create(url, connectTimeout, readTimeout);
    }
}
