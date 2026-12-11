package com.openstore.inventory.infrastructure.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
