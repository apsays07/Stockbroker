package com.riseup.backend.security.config;

import com.riseup.backend.security.jwt.JwtAuthenticationEntryPoint;
import com.riseup.backend.security.jwt.JwtAuthenticationFilter;
import com.riseup.backend.security.jwt.JwtTokenProvider;
import com.riseup.backend.security.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Qualifier;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.web.servlet.HandlerExceptionResolver;

import io.micrometer.tracing.Tracer;
import com.riseup.backend.security.filter.MdcContextFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint unauthorizedHandler;
    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService customUserDetailsService;
    private final HandlerExceptionResolver resolver;
    private final Tracer tracer;

    public SecurityConfig(
            JwtAuthenticationEntryPoint unauthorizedHandler, 
            JwtTokenProvider tokenProvider,
            CustomUserDetailsService customUserDetailsService,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver,
            Tracer tracer) {
        this.unauthorizedHandler = unauthorizedHandler;
        this.tokenProvider = tokenProvider;
        this.customUserDetailsService = customUserDetailsService;
        this.resolver = resolver;
        this.tracer = tracer;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(tokenProvider, customUserDetailsService, resolver);
    }

    @Bean
    public MdcContextFilter mdcContextFilter() {
        return new MdcContextFilter(tracer);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/refresh",
                    "/api/auth/verify-email",
                    "/api/auth/forgot-password",
                    "/api/auth/reset-password",
                    "/api/auth/resend-otp",
                    "/api/auth/send-mobile-otp",
                    "/api/auth/verify-mobile-otp",
                    "/api/auth/resend-mobile-otp",
                    "/api/auth/verification-status",
                    "/api/auth/verification-method",
                    "/api/internal/**"
                ).permitAll()
                .requestMatchers(EndpointRequest.to("health", "info", "prometheus", "circuitbreakers", "retries", "ratelimiters", "bulkheads", "timelimiters")).permitAll()
                .requestMatchers(EndpointRequest.to("metrics")).hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/stocks", "/api/stocks/search", "/api/stocks/sectors", "/api/stocks/{symbol}").permitAll()
                .requestMatchers("/ws/**", "/ws-connect/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/watchlist/**").authenticated()
                .requestMatchers("/api/wallet/**").authenticated()
                .requestMatchers("/api/portfolio/**").authenticated()
                .requestMatchers("/api/trades/**").authenticated()
                .requestMatchers("/api/dashboard/**").authenticated()
                .requestMatchers("/api/notifications/**").authenticated()
                .requestMatchers("/api/alerts/**").authenticated()
                .requestMatchers("/api/orders/**").authenticated()
                .anyRequest().authenticated()
            );

        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        http.addFilterAfter(mdcContextFilter(), JwtAuthenticationFilter.class);

        return http.build();
    }
}
