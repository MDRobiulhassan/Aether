package com.aether.controlplane.common.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // ---- Custom Exceptions ----

    private static ProblemDetail problem(ErrorCode ec, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(ec.getStatus(), detail);
        pd.setTitle(ec.getTitle());
        pd.setType(URI.create("urn:aether:error:" + ec.name().toLowerCase().replace('_', '-')));
        pd.setProperty("code", ec.name());
        String traceId = MDC.get("traceId");
        if (traceId != null) {
            pd.setProperty("traceId", traceId);
        }
        return pd;
    }

    // ---- Spring Security ----

    private static HttpHeaders headersFor(ApiException ex) {
        HttpHeaders headers = new HttpHeaders();
        ErrorCode ec = ex.getErrorCode();
        if (ec.getStatus() == HttpStatus.UNAUTHORIZED) {
            headers.set(HttpHeaders.WWW_AUTHENTICATE, challenge(ec));
        }
        if (ex instanceof TooManyRequestsException t) {
            headers.set(HttpHeaders.RETRY_AFTER, String.valueOf(t.getRetryAfter().toSeconds()));
        }
        return headers;
    }

    private static String challenge(ErrorCode ec) {
        return switch (ec) {
            case TOKEN_EXPIRED -> "Bearer realm=\"aether\", error=\"invalid_token\", error_description=\"expired\"";
            case TOKEN_INVALID, API_KEY_INVALID -> "Bearer realm=\"aether\", error=\"invalid_token\"";
            default -> "Bearer realm=\"aether\"";
        };
    }

    // ---- validation / parsing ----

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Object> handleApi(ApiException ex) {
        return respond(ex);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthentication(AuthenticationException ex) {
        return respond(new ApiException(ErrorCode.UNAUTHENTICATED, "Authentication is required."));
    }

    // ---- Method Security ----
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex) {
        return respond(new ApiException(ErrorCode.ACCESS_DENIED,
            "You do not have permission to perform this action."));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> Map.of("field", fe.getField(),
                "message", Objects.toString(fe.getDefaultMessage(), "invalid")))
            .toList();
        ProblemDetail pd = problem(ErrorCode.VALIDATION_FAILED, "One or more fields are invalid.");
        pd.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(pd);
    }

    // ---- Persistence Layer ----

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        return ResponseEntity.badRequest()
            .body(problem(ErrorCode.VALIDATION_FAILED, "One or more parameters are invalid."));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex) {
        return ResponseEntity.badRequest()
            .body(problem(ErrorCode.VALIDATION_FAILED, "One or more parameters are invalid."));
    }

    // ---- Last Resort ----

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        return ResponseEntity.badRequest()
            .body(problem(ErrorCode.MALFORMED_REQUEST, "Request body is missing or malformed."));
    }

    // ---- Helpers ----

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return respond(new ApiException(ErrorCode.CONFLICT, "The request conflicts with existing data."));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Object> handleOptimisticLock(OptimisticLockingFailureException ex) {
        return respond(new ApiException(ErrorCode.CONFLICT,
            "The resource was modified concurrently. Reload and retry."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(problem(ErrorCode.INTERNAL_ERROR, "An unexpected error occurred."));
    }

    private ResponseEntity<Object> respond(ApiException ex) {
        ErrorCode ec = ex.getErrorCode();
        logApi(ex);
        ProblemDetail pd = problem(ec, ex.getMessage());
        ex.getExtensions().forEach(pd::setProperty);
        return ResponseEntity.status(ec.getStatus()).headers(headersFor(ex)).body(pd);
    }

    private void logApi(ApiException ex) {
        ErrorCode ec = ex.getErrorCode();
        if (ec.getStatus().is5xxServerError()) {
            log.error("API error {}", ec, ex);
        } else if (ec == ErrorCode.REFRESH_TOKEN_REUSED) {
            log.warn("Refresh token reuse detected");   // security event
        } else {
            log.debug("API error {}: {}", ec, ex.getMessage());
        }
    }
}
