
package com.ticket.system.config;

import com.ticket.system.security.JwtAuthEntryPoint;
import com.ticket.system.security.JwtAuthTokenFilter;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthEntryPoint unauthorizedHandler;
    private final JwtAuthTokenFilter jwtAuthTokenFilter;

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig
    ) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .cors(cors -> {})

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(unauthorizedHandler)
                )

                .authorizeHttpRequests(requests -> requests

                        // CORS preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Public authentication endpoints


                        .requestMatchers(
                                HttpMethod.POST,
                                "https://incubyte-event-ticket-booking-iota.vercel.app/api/v1/auth/register",
                                "https://incubyte-event-ticket-booking-iota.vercel.app/api/v1/auth/login"
                        ).permitAll()

                        // Admin-only endpoints
                        .requestMatchers("https://incubyte-event-ticket-booking-iota.vercel.app/api/v1/admin/**").hasRole("ADMIN")

                        // Public API documentation
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // All remaining endpoints require authentication
                        .anyRequest().authenticated()
                );

        http.addFilterBefore(
                jwtAuthTokenFilter,
                UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }
}
