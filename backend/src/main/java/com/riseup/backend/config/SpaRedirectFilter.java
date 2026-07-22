package com.riseup.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Pattern;

@Component
public class SpaRedirectFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(SpaRedirectFilter.class);
    private final Pattern fileExtensionPattern = Pattern.compile(".*\\.[a-zA-Z0-9]+$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        // Check if the request is a GET, not for an API, not for a WebSocket connection,
        // and doesn't look like a static asset request (no file extension)
        if ("GET".equals(request.getMethod()) 
                && !path.startsWith("/api") 
                && !path.startsWith("/ws") 
                && !path.startsWith("/actuator") 
                && !path.startsWith("/swagger-ui")
                && !path.startsWith("/v3/api-docs")
                && !path.equals("/")
                && !fileExtensionPattern.matcher(path).matches()) {
            
            log.info("SPA routing fallback: Forwarding {} to /index.html", path);
            request.getRequestDispatcher("/index.html").forward(request, response);
        } else {
            filterChain.doFilter(request, response);
        }
    }
}
