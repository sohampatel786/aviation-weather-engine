package com.weatherrisk.config;

import com.aviation.core.calc.CrosswindCalculator;
import com.aviation.core.calc.RunwayLengthCalculator;
import com.aviation.core.parser.MetarParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Configuration class that registers Phase 1 pure Java components as Spring Beans.
 *
 * =========================================================================
 * ARCHITECTURAL CONTEXT (Dependency Injection / Inversion of Control):
 * =========================================================================
 * The classes MetarParser, CrosswindCalculator, and RunwayLengthCalculator in
 * package com.aviation.core were written in Phase 1 as framework-agnostic pure Java.
 *
 * Rather than polluting domain business logic with Spring annotations (@Component),
 * this @Configuration class explicitly creates and registers them in the
 * Spring IoC ApplicationContext.
 *
 * This allows Phase 3 Services (like WeatherRiskService) to receive them via
 * constructor injection (@RequiredArgsConstructor) while keeping Phase 1
 * independently testable without the Spring framework.
 * =========================================================================
 */
@Configuration
public class CoreBeansConfig {

    @Bean
    public MetarParser metarParser() {
        return new MetarParser();
    }

    @Bean
    public CrosswindCalculator crosswindCalculator() {
        return new CrosswindCalculator();
    }

    @Bean
    public RunwayLengthCalculator runwayLengthCalculator() {
        return new RunwayLengthCalculator();
    }
}
