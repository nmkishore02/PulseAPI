package com.pulseapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. {@code @SpringBootApplication} turns on component scanning for
 * everything under {@code com.pulseapi} and auto-configures the web server,
 * JPA and the datasource from what is on the classpath and in
 * application.properties.
 */
@SpringBootApplication
public class PulseApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PulseApiApplication.class, args);
    }
}
