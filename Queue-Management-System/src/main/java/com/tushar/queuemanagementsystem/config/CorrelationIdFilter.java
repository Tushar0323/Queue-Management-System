package com.tushar.queuemanagementsystem.config;

import java.io.IOException;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filter to add and propagate correlation IDs for request tracking
 * Useful for debugging and monitoring distributed requests
 */
@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String CORRELATION_ID_MDC = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // Get or generate correlation ID
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        // Add to response headers so client receives the same ID
        response.addHeader(CORRELATION_ID_HEADER, correlationId);

        // Add to MDC for logging (requires org.slf4j:slf4j-api)
        org.slf4j.MDC.put(CORRELATION_ID_MDC, correlationId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            // Clean up MDC
            org.slf4j.MDC.remove(CORRELATION_ID_MDC);
        }
    }
}
