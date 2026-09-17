package com.weatherrisk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Aviation Weather Parser & Route Risk Engine.
 *
 * Scans components in:
 * - com.weatherrisk (Spring Boot entities, repositories, services, controllers)
 * - com.aviation.core (Pure Java domain calculators, registered via CoreBeansConfig)
 */
@SpringBootApplication(scanBasePackages = {"com.weatherrisk", "com.aviation.core"})
public class AviationWeatherApplication {

    public static void main(String[] args) {
        SpringApplication.run(AviationWeatherApplication.class, args);
    }
}
