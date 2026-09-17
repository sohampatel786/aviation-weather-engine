package com.weatherrisk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application entry point for the Aviation Weather Parser & Route Risk Engine.
 *
 * ARCHITECTURAL CONTEXT (Spring IoC / Component Scanning):
 * The @SpringBootApplication annotation is a meta-annotation that bundles three core annotations:
 *
 * 1. @Configuration: Tags this class as a source of bean definitions for the ApplicationContext.
 * 2. @EnableAutoConfiguration: Instructs Spring Boot to automatically configure beans based
 *    on jar dependencies present on the classpath (e.g., configuring Tomcat, Hibernate SessionFactory,
 *    HikariCP connection pool, and SecurityFilterChain).
 * 3. @ComponentScan: Scans packages for Spring-managed components (@Component, @Service,
 *    @Repository, @Controller, @Configuration).
 *
 * We explicitly configure scanBasePackages to include both:
 * - "com.weatherrisk": The Spring Boot enterprise layer (Entities, Repositories, Services, Controllers, Config).
 * - "com.aviation.core": The pure Java core domain layer from Phase 1 (Parsers, Calculators),
 *   allowing them to be injected via Spring Dependency Injection in Phase 3.
 */
@SpringBootApplication(scanBasePackages = {"com.weatherrisk", "com.aviation.core"})
public class AviationWeatherApplication {

    public static void main(String[] args) {
        SpringApplication.run(AviationWeatherApplication.class, args);
    }
}
