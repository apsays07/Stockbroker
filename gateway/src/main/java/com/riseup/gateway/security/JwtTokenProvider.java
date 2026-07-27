package com.riseup.gateway.security;

import com.riseup.backend.core.exception.TokenExpiredException;
import com.riseup.backend.core.exception.TokenValidationException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final Key key;

    public JwtTokenProvider(@Value("${jwt.secret}") String jwtSecret) {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    public Claims getClaimsFromJWT(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String authToken) {
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(authToken).getBody();
            
            if (claims.getSubject() == null || claims.getSubject().isBlank()) {
                throw new TokenValidationException("JWT subject claim is missing");
            }

            Date notBefore = claims.getNotBefore();
            if (notBefore != null && notBefore.after(new Date())) {
                throw new TokenValidationException("JWT token is not active yet");
            }
            
            return true;
        } catch (io.jsonwebtoken.security.SecurityException | MalformedJwtException e) {
            throw new TokenValidationException("Invalid JWT signature");
        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("Expired JWT token");
        } catch (UnsupportedJwtException e) {
            throw new TokenValidationException("Unsupported JWT token");
        } catch (IllegalArgumentException e) {
            throw new TokenValidationException("JWT claims string is empty");
        }
    }
}
