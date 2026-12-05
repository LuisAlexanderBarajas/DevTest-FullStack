package com.katamid.backend.config;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void shouldReuseValidTraceIdAndClearMdcAfterRequest() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("X-Trace-Id", "upstream-123");

        filter.doFilterInternal(request, response, (req, res) ->
                assertEquals("upstream-123", MDC.get("traceId")));

        assertEquals("upstream-123", response.getHeader("X-Trace-Id"));
        assertNull(MDC.get("traceId"));
    }

    @Test
    void shouldGenerateTraceIdAndClearMdcWhenRequestFails() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> traceIdDuringRequest = new AtomicReference<>();

        assertThrows(IOException.class, () -> filter.doFilterInternal(request, response, (req, res) -> {
            traceIdDuringRequest.set(MDC.get("traceId"));
            throw new IOException("request failed");
        }));

        assertTrue(UUID.fromString(traceIdDuringRequest.get()) != null);
        assertEquals(traceIdDuringRequest.get(), response.getHeader("X-Trace-Id"));
        assertNull(MDC.get("traceId"));
    }

    @Test
    void shouldReplaceInvalidTraceId() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("X-Trace-Id", "invalid trace\nvalue");

        filter.doFilterInternal(request, response, (req, res) -> { });

        assertTrue(response.getHeader("X-Trace-Id").matches("[0-9a-f-]{36}"));
        assertNull(MDC.get("traceId"));
    }
}