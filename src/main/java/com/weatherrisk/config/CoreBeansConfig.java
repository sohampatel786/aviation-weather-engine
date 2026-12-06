package com.weatherrisk.config;

import com.aviation.core.calc.CrosswindCalculator;
import com.aviation.core.calc.RunwayLengthCalculator;
import com.aviation.core.parser.MetarParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers Phase 1 pure Java calculation classes as Spring Beans
 * so they can be injected into Phase 2+ services using @Autowired / @RequiredArgsConstructor.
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
