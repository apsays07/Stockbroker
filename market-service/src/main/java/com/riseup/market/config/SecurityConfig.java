package com.riseup.market.config;

import com.riseup.market.security.JwtAuthenticationEntryPoint;
import com.riseup.market.security.JwtAuthenticationConverter;
import com.riseup.market.security.MdcContextFilter;
import io.micrometer.tracing.Tracer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint unauthorizedHandler;
    private final JwtAuthenticationConverter jwtAuthenticationConverter;
    private final Tracer tracer;
    private final String jwtSecret;

    public SecurityConfig(
            JwtAuthenticationEntryPoint unauthorizedHandler,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            Tracer tracer,
            @Value("${jwt.secret}") String jwtSecret) {
        this.unauthorizedHandler = unauthorizedHandler;
        this.jwtAuthenticationConverter = jwtAuthenticationConverter;
        this.tracer = tracer;
        this.jwtSecret = jwtSecret;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKey secretKey = new SecretKeySpec(jwtSecret.getBytes(), "HMACSHA256");
        return NimbusJwtDecoder.withSecretKey(secretKey).build();
    }

    @Bean
    public MdcContextFilter mdcContextFilter() {
        return new MdcContextFilter(tracer);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(EndpointRequest.to("health", "info", "prometheus")).permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/stocks").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/stocks/{symbol}").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/stocks/search").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/stocks/sectors").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/market/overview").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/market/indices").permitAll()
                .requestMatchers("/api/v1/market/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/stocks/**").authenticated()
                .requestMatchers("/api/v1/watchlist/**").authenticated()
                .requestMatchers("/api/v1/market/**").authenticated()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
            );

        http.addFilterAfter(mdcContextFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
