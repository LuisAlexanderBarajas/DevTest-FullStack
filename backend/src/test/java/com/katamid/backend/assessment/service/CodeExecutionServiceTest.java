package com.katamid.backend.assessment.service;

import com.katamid.backend.assessment.service.strategy.CodeExecutorFactory;
import com.katamid.backend.assessment.service.strategy.CodeExecutorStrategy;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;
import org.slf4j.MDC;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CodeExecutionServiceTest {

    @Mock
    private CodeExecutorFactory executorFactory;

    @Mock
    private CodeExecutorStrategy strategy;

    private CodeExecutionService codeExecutionService;

    private SimpleMeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        codeExecutionService = new CodeExecutionService(executorFactory, meterRegistry);
        MDC.clear();
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
        meterRegistry.close();
    }

    @Test
    void deberiaEjecutarTestCorrectamente() {
        when(executorFactory.getStrategy("java")).thenReturn(strategy);
        when(strategy.getFileName()).thenReturn("Main.java");
        when(strategy.getDockerImage()).thenReturn("eclipse-temurin:17-jdk-alpine");
        when(strategy.getRunCommand()).thenReturn("javac Main.java && java Main");

        try (MockedConstruction<ProcessBuilder> mockedProcessBuilder = mockConstruction(ProcessBuilder.class, (mock, context) -> {
            Process mockProcess = mock(Process.class);
            when(mockProcess.waitFor(5, TimeUnit.SECONDS)).thenReturn(true);

            InputStream mockInputStream = new ByteArrayInputStream("Ejecucion exitosa".getBytes());
            when(mockProcess.getInputStream()).thenReturn(mockInputStream);

            when(mock.start()).thenReturn(mockProcess);
        })) {
            String result = codeExecutionService.executeTest("codigo_java", "java", "entrada");

            assertEquals("Ejecucion exitosa", result);
                assertEquals(1.0, meterRegistry.get("sandbox.executions")
                    .tag("language", "java").tag("status", "success").counter().count());
                assertEquals(1, meterRegistry.get("sandbox.duration").tag("language", "java").timer().count());
        }
    }

    @Test
    void deberiaRetornarTimeoutSiExcedeElTiempo() {
        when(executorFactory.getStrategy("python")).thenReturn(strategy);
        when(strategy.getFileName()).thenReturn("script.py");
        when(strategy.getDockerImage()).thenReturn("python:3.9-slim");
        when(strategy.getRunCommand()).thenReturn("python script.py");

        try (MockedConstruction<ProcessBuilder> mockedProcessBuilder = mockConstruction(ProcessBuilder.class, (mock, context) -> {
            Process mockProcess = mock(Process.class);
            when(mockProcess.waitFor(5, TimeUnit.SECONDS)).thenReturn(false);

            when(mock.start()).thenReturn(mockProcess);
        })) {
            String result = codeExecutionService.executeTest("codigo_python", "python", "entrada");

            assertEquals("Error: Tiempo límite de ejecución excedido (Timeout).", result);
                assertEquals(1.0, meterRegistry.get("sandbox.executions")
                    .tag("language", "python").tag("status", "timeout").counter().count());
        }
    }

    @Test
    void deberiaRetornarErrorInternoSiOcurreExcepcion() {
        when(executorFactory.getStrategy("javascript")).thenThrow(new IllegalArgumentException("Lenguaje no soportado"));

        String result = codeExecutionService.executeTest("codigo_js", "javascript", "entrada");

        assertTrue(result.startsWith("Error interno de ejecución:"));
        assertTrue(result.contains("Lenguaje no soportado"));
        assertEquals(1.0, meterRegistry.get("sandbox.executions")
                .tag("language", "javascript").tag("status", "error").counter().count());
    }

    @Test
    void deberiaConservarTraceIdYLimpiarMdcTemporalDelSandbox() {
        when(executorFactory.getStrategy("java")).thenThrow(new IllegalArgumentException("fallo"));
        MDC.put("traceId", "trace-123");
        MDC.put("userId", "42");

        codeExecutionService.executeTest("codigo_java", "java", "entrada");

        assertEquals("trace-123", MDC.get("traceId"));
        assertEquals("42", MDC.get("userId"));
        assertNull(MDC.get("language"));
    }
}