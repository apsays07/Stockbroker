package com.riseup.monitoring.config;

import com.riseup.monitoring.security.JwtAuthenticationConverter;
import com.riseup.monitoring.security.JwtAuthenticationEntryPoint;
import com.riseup.monitoring.security.MdcContextFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationConverter jwtAuthenticationConverter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final MdcContextFilter mdcContextFilter;

    public SecurityConfig(JwtAuthenticationConverter jwtAuthenticationConverter,
                          JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                          MdcContextFilter mdcContextFilter) {
        this.jwtAuthenticationConverter = jwtAuthenticationConverter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.mdcContextFilter = mdcContextFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(jwtAuthenticationEntryPoint))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**", "/swagger-ui/**", "/v3/api-docs/**", "/ws/monitoring/**").permitAll()
                .requestMatchers("/api/v1/admin/monitoring/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(mdcContextFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthenticationConverter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
