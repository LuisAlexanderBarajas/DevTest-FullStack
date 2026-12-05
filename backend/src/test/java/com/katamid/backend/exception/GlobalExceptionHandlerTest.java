package com.katamid.backend.exception;

import com.katamid.backend.auth.dto.RegisterRequestDTO;
import jakarta.validation.Valid;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @RestController
    static class TestController {
        @GetMapping("/test-conflict")
        public void throwConflict() {
            throw new DataIntegrityViolationException("database detail");
        }

        @GetMapping("/test-not-found")
        public void throwNotFound() {
            throw new ResourceNotFoundException("Assessment not found.");
        }

        @GetMapping("/test-business-conflict")
        public void throwBusinessConflict() {
            throw new IllegalStateException("Already completed.");
        }

        @GetMapping("/test-authentication")
        public void throwAuthentication() {
            throw new InvalidCredentialsException();
        }

        @GetMapping("/test-denied")
        public void throwDenied() {
            throw new AccessDeniedException("restricted");
        }

        @GetMapping("/test-illegal-argument")
        public void throwIllegalArgument() {
            throw new IllegalArgumentException("Unsupported language.");
        }

        @GetMapping("/test-exception")
        public void throwException() throws Exception {
            throw new Exception("internal database secret");
        }

        @PostMapping("/test-validation")
        public void validate(@Valid @RequestBody RegisterRequestDTO request) {
        }
    }

    @BeforeEach
    void setUp() {
        MDC.put("traceId", "trace-test-123");
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void shouldReturnProblemDetailForValidationWithTraceFields() throws Exception {
        mockMvc.perform(post("/test-validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_PROBLEM_JSON)
                        .content("{\"username\":\"ab\",\"password\":\"short\",\"email\":\"bad\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("La solicitud contiene campos inválidos."))
                .andExpect(jsonPath("$.instance").value("/test-validation"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.traceId").value("trace-test-123"))
                .andExpect(jsonPath("$.errors.username").isArray())
                .andExpect(jsonPath("$.errors.password").isArray())
                .andExpect(jsonPath("$.errors.email").isArray());
    }

    @Test
    void shouldMapMalformedJsonToBadRequest() throws Exception {
        mockMvc.perform(post("/test-validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_PROBLEM_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldMapIllegalArgumentToBadRequest() throws Exception {
        mockMvc.perform(get("/test-illegal-argument").accept(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Unsupported language."));
    }

    @Test
    void shouldMapMissingResourceToNotFound() throws Exception {
        mockMvc.perform(get("/test-not-found").accept(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Assessment not found."));
    }

    @Test
    void shouldMapBusinessAndDataConflictsToConflict() throws Exception {
        mockMvc.perform(get("/test-business-conflict").accept(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
        mockMvc.perform(get("/test-conflict").accept(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La operación entra en conflicto con los datos existentes."));
    }

    @Test
    void shouldKeepAuthenticationAndAuthorizationStatusesOutOfGenericHandler() throws Exception {
        mockMvc.perform(get("/test-authentication").accept(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        mockMvc.perform(get("/test-denied").accept(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void shouldHideUnexpectedExceptionDetailAndUseInternalServerError() throws Exception {
        mockMvc.perform(get("/test-exception").accept(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail", not(containsString("database secret"))))
                .andExpect(jsonPath("$.detail").value("Ocurrió un error interno. Inténtalo de nuevo más tarde."));
    }
}