package com.carrental.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.carrental.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/api/auth/**").permitAll()

                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // Monitoring (Actuator)
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/actuator/**").hasRole("ADMIN")

                // Branch management
                .requestMatchers(HttpMethod.GET, "/api/branches/**")
                    .hasAnyRole("CUSTOMER", "STAFF", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/branches/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/branches/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/branches/**")
                    .hasRole("ADMIN")

                // Car management
                .requestMatchers(HttpMethod.GET, "/api/cars/**")
                    .hasAnyRole("CUSTOMER", "STAFF", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/cars/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/cars/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/cars/**")
                    .hasRole("ADMIN")

                // Maintenance management
                .requestMatchers(HttpMethod.GET, "/api/maintenance/**")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.POST, "/api/maintenance/**")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.PUT, "/api/maintenance/**")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.DELETE, "/api/maintenance/**")
                    .hasRole("ADMIN")

                // Rental management
                .requestMatchers(HttpMethod.GET, "/api/rentals", "/api/rentals/paged")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.POST, "/api/rentals")
                    .authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/rentals/*/pickup")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.PUT, "/api/rentals/*/return")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.GET, "/api/rentals/utilisation/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/rentals/**")
                    .hasRole("ADMIN")
                .requestMatchers("/api/rentals/**")
                    .authenticated()

                // Customer profile & licence upload - authenticated users
                .requestMatchers(HttpMethod.GET, "/api/customers/me")
                    .authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/customers/me")
                    .authenticated()
                .requestMatchers(HttpMethod.POST, "/api/customers/me/license")
                    .authenticated()

                // Staff/Admin licence upload & verification
                .requestMatchers(HttpMethod.POST, "/api/customers/*/license")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.PUT, "/api/customers/*/verify-license")
                    .hasAnyRole("ADMIN", "STAFF")

                // Admin-only customer management
                .requestMatchers(HttpMethod.POST, "/api/customers")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/customers", "/api/customers/paged")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.GET, "/api/customers/*")
                    .hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.DELETE, "/api/customers/**")
                    .hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
