package com.katamid.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail problem = createProblem(HttpStatus.BAD_REQUEST,
                "La solicitud contiene campos inválidos.", request);
        logClientError(HttpStatus.BAD_REQUEST, ex, request, "validation failed");
        Map<String, List<String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.groupingBy(FieldError::getField, LinkedHashMap::new,
                        Collectors.mapping(FieldError::getDefaultMessage, Collectors.toList())));
        problem.setProperty("errors", errors);
        return respond(HttpStatus.BAD_REQUEST, problem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleMalformedJson(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
                logClientError(HttpStatus.BAD_REQUEST, ex, request, "malformed JSON");
        return respond(HttpStatus.BAD_REQUEST, createProblem(HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no contiene JSON válido.", request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {
        logClientError(HttpStatus.BAD_REQUEST, ex, request,
                safeDetail(ex.getMessage(), "invalid argument"));
        return respond(HttpStatus.BAD_REQUEST, createProblem(HttpStatus.BAD_REQUEST,
                safeDetail(ex.getMessage(), "La solicitud contiene un argumento inválido."), request));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
                logClientError(HttpStatus.NOT_FOUND, ex, request, ex.getMessage());
        return respond(HttpStatus.NOT_FOUND, createProblem(HttpStatus.NOT_FOUND, ex.getMessage(), request));
    }

    @ExceptionHandler({BusinessRuleException.class, IllegalStateException.class})
    public ResponseEntity<ProblemDetail> handleBusinessConflict(
            RuntimeException ex, HttpServletRequest request) {
        logClientError(HttpStatus.CONFLICT, ex, request,
                safeDetail(ex.getMessage(), "conflict with current state"));
        return respond(HttpStatus.CONFLICT, createProblem(HttpStatus.CONFLICT,
                safeDetail(ex.getMessage(), "La solicitud entra en conflicto con el estado actual."), request));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {
                logClientError(HttpStatus.CONFLICT, ex, request, "conflict with existing data");
        return respond(HttpStatus.CONFLICT, createProblem(HttpStatus.CONFLICT,
                "La operación entra en conflicto con los datos existentes.", request));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthentication(
            AuthenticationException ex, HttpServletRequest request) {
                logClientError(HttpStatus.UNAUTHORIZED, ex, request, "invalid credentials");
        return respond(HttpStatus.UNAUTHORIZED, createProblem(HttpStatus.UNAUTHORIZED,
                "Las credenciales no son válidas.", request));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return respond(HttpStatus.FORBIDDEN, createProblem(HttpStatus.FORBIDDEN,
                "No tienes permiso para realizar esta operación.", request));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(
            Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception while processing request path={}", request.getRequestURI(), ex);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR,
                createProblem(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Ocurrió un error interno. Inténtalo de nuevo más tarde.", request));
    }

    private ProblemDetail createProblem(HttpStatus status, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty("traceId", Objects.requireNonNullElse(MDC.get("traceId"), "unavailable"));
        return problem;
    }

    private ResponseEntity<ProblemDetail> respond(HttpStatus status, ProblemDetail problem) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

        private void logClientError(HttpStatus status, Exception ex, HttpServletRequest request, String reason) {
                String conciseReason = reason == null ? "request rejected" : reason.replaceAll("\\s+", " ").trim();
                if (conciseReason.length() > 160) {
                        conciseReason = conciseReason.substring(0, 157) + "...";
                }
                log.warn("HTTP {} {} {} {}: {}", status.value(), request.getMethod(), request.getRequestURI(),
                                ex.getClass().getSimpleName(), conciseReason);
        }

    private String safeDetail(String detail, String fallback) {
        return detail == null || detail.isBlank() ? fallback : detail;
    }
}