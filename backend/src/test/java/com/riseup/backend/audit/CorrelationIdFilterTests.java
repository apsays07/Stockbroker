package com.riseup.backend.audit;

import com.riseup.backend.security.filter.CorrelationIdFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;

import static org.mockito.Mockito.verify;

public class CorrelationIdFilterTests {

    @Test
    public void testFilterGeneratesCorrelationId() throws ServletException, IOException {
        CorrelationIdFilter filter = new CorrelationIdFilter();

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        FilterChain filterChain = Mockito.mock(FilterChain.class);

        Mockito.when(request.getHeader("X-Correlation-ID")).thenReturn(null);

        filter.doFilter(request, response, filterChain);

        verify(response).setHeader(Mockito.eq("X-Correlation-ID"), Mockito.anyString());
        verify(filterChain).doFilter(request, response);
    }
}
