package com.westminster.food_delivery.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

// A configuration class: its job is to create objects (beans) for Spring
@Configuration
public class AppConfig {

    // A Clock bean lets the service ask "what time is it now?" in a way tests can control
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}