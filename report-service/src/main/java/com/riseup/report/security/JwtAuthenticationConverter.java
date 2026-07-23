package com.riseup.report.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Value("${jwt.secret:9a65632d3f4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f}")
    private String jwtSecret;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
                    .build()
                    .parseClaimsJws(jwt.getTokenValue())
                    .getBody();

            String userIdStr = claims.getSubject();
            UUID userId = UUID.fromString(userIdStr);
            String email = claims.get("email", String.class);
            String username = claims.get("username", String.class);

            List<String> roles = (List<String>) claims.get("roles");
            List<SimpleGrantedAuthority> authorities = roles != null
                    ? roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).collect(Collectors.toList())
                    : List.of(new SimpleGrantedAuthority("ROLE_USER"));

            UserPrincipal principal = new UserPrincipal(userId, username != null ? username : email, email, authorities);
            return new UsernamePasswordAuthenticationToken(principal, jwt, authorities);
        } catch (Exception ex) {
            String userIdStr = jwt.getSubject();
            UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : UUID.randomUUID();
            UserPrincipal principal = new UserPrincipal(userId, "user", "user@riseup.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
            return new UsernamePasswordAuthenticationToken(principal, jwt, principal.getAuthorities());
        }
    }
}
