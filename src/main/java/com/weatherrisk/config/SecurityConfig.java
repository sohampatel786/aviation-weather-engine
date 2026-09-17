package com.weatherrisk.config;

import com.weatherrisk.security.AuthEntryPointJwt;
import com.weatherrisk.security.AuthTokenFilter;
import com.weatherrisk.security.CustomAccessDeniedHandler;
import com.weatherrisk.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Complete Phase 4 Spring Security Configuration with JWT & Role-Based Access Control (RBAC).
 *
 * =========================================================================
 * SYLLABUS TOPICS COVERED:
 * =========================================================================
 * 1. SecurityFilterChain Bean: Defines the security filter chain architecture.
 * 2. PasswordEncoder (BCrypt): Industry-standard salted cryptographic hashing.
 * 3. DaoAuthenticationProvider: Integrates UserDetailsService + PasswordEncoder.
 * 4. AuthenticationManager: Programmatic authentication for login endpoint.
 * 5. Stateless Session Management: SessionCreationPolicy.STATELESS (no HttpSession).
 * 6. JWT OncePerRequestFilter: Positioned before UsernamePasswordAuthenticationFilter.
 * 7. Exception Handling: Custom 401 (AuthEntryPointJwt) & 403 (CustomAccessDeniedHandler).
 * 8. Method-Level Security: @EnableMethodSecurity(prePostEnabled = true) enables
 *    @PreAuthorize("hasRole('ADMIN')") on controller methods.
 * =========================================================================
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final AuthEntryPointJwt authEntryPointJwt;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final AuthTokenFilter authTokenFilter;

    /**
     * BCrypt password encoder bean using 10 rounds of hashing.
     * Produces 60-character bcrypt hash strings.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * DaoAuthenticationProvider connects UserDetailsService with BCryptPasswordEncoder.
     * Used by AuthenticationManager during the authentication process.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * AuthenticationManager bean exposed for injection into AuthController / AuthService.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Defines the complete Spring Security Filter Chain for the application.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Enable CORS & Disable CSRF protection for stateless REST APIs
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)

            // 2. Custom JSON Exception Handlers for 401 and 403
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(authEntryPointJwt)
                .accessDeniedHandler(accessDeniedHandler)
            )

            // 3. Stateless session management — server never creates an HttpSession
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 4. URL-level authorization rules (complemented by @PreAuthorize on methods)
            .authorizeHttpRequests(auth -> auth
                // Public authentication endpoints (login, register)
                .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                .requestMatchers("/api/auth/me").authenticated()

                // Public weather viewing and risk evaluation endpoints
                .requestMatchers(HttpMethod.GET, "/api/airports/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/aircraft/**").permitAll()
                .requestMatchers("/api/risk/**").permitAll()
                .requestMatchers("/api/route/**").permitAll()

                // Error, actuator and static resources
                .requestMatchers("/error").permitAll()
                .requestMatchers("/actuator/health").permitAll()

                // All other endpoints require authentication
                .anyRequest().authenticated()
            )

            // 5. Position custom JWT filter BEFORE the standard authentication filter
            .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);

        // Set the authentication provider
        http.authenticationProvider(authenticationProvider());

        return http.build();
    }
}
