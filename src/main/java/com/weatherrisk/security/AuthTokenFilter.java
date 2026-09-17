package com.weatherrisk.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter extending OncePerRequestFilter.
 *
 * =========================================================================
 * ARCHITECTURAL CONTEXT (Filter Chain & SecurityContextHolder):
 * =========================================================================
 * Spring Security uses a chain of filters (SecurityFilterChain). This filter
 * is positioned BEFORE the standard UsernamePasswordAuthenticationFilter.
 *
 * On EVERY incoming HTTP request:
 * 1. Extracts Bearer token from "Authorization" header
 * 2. Validates JWT signature & expiration via JwtUtils
 * 3. Extracts username and loads UserDetails from database
 * 3. Creates UsernamePasswordAuthenticationToken with authorities
 * 4. Populates SecurityContextHolder.getContext().setAuthentication(auth)
 *
 * The SecurityContextHolder is a ThreadLocal that holds the Authentication
 * object for the current request thread. Once populated, any downstream
 * component (controllers, @PreAuthorize, services) can access it via
 * SecurityContextHolder.getContext().getAuthentication().
 * =========================================================================
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthTokenFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        try {
            String jwt = parseJwt(request);
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // =========================================================================
                // KEY STEP: Populate SecurityContextHolder - this is how Spring Security
                // knows the current request is authenticated and who the principal is.
                // Downstream @PreAuthorize checks and SecurityContextHolder.getContext()
                // will see this Authentication object.
                // =========================================================================
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage(), e);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts Bearer token from Authorization header.
     * Expected format: "Bearer <token>"
     */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader(jwtUtils.getHeaderString());
        String prefix = jwtUtils.getTokenPrefix();

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(prefix + " ")) {
            return headerAuth.substring(prefix.length() + 1);
        }
        return null;
    }
}