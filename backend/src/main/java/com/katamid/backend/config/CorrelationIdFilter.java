package com.katamid.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String TRACE_ID_MDC_KEY = "traceId";
    private static final Pattern VALID_TRACE_ID = Pattern.compile("[A-Za-z0-9._-]{1,128}");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String suppliedTraceId = request.getHeader(TRACE_ID_HEADER);
        String traceId = suppliedTraceId != null && VALID_TRACE_ID.matcher(suppliedTraceId).matches()
                ? suppliedTraceId
                : UUID.randomUUID().toString();

        MDC.clear();
        MDC.put(TRACE_ID_MDC_KEY, traceId);
        response.setHeader(TRACE_ID_HEADER, traceId);
        long startTime = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } finally {
            String requestUri = request.getRequestURI();
            if (!requestUri.equals("/actuator/health") && !requestUri.startsWith("/actuator/health/")) {
                long durationMs = (System.nanoTime() - startTime) / 1_000_000;
                log.info("HTTP {} {} -> {} ({}ms)", request.getMethod(), requestUri,
                        response.getStatus(), durationMs);
            }
            MDC.clear();
        }
    }
}