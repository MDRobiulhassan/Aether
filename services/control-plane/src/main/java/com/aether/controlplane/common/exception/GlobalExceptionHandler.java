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

    private static ProblemDetail problem(ErrorCode errorCode, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(errorCode.getStatus(), detail);
        problemDetail.setTitle(errorCode.getTitle());
        problemDetail.setType(URI.create("urn:aether:error:" + errorCode.name().toLowerCase().replace('_', '-')));
        problemDetail.setProperty("code", errorCode.name());
        String traceId = MDC.get("traceId");
        if (traceId != null) {
            problemDetail.setProperty("traceId", traceId);
        }
        return problemDetail;
    }

    // ---- Spring Security ----

    private static HttpHeaders headersFor(ApiException exception) {
        HttpHeaders headers = new HttpHeaders();
        ErrorCode errorCode = exception.getErrorCode();
        if (errorCode.getStatus() == HttpStatus.UNAUTHORIZED) {
            headers.set(HttpHeaders.WWW_AUTHENTICATE, challenge(errorCode));
        }
        if (exception instanceof TooManyRequestsException rateLimitException) {
            headers.set(HttpHeaders.RETRY_AFTER, String.valueOf(rateLimitException.getRetryAfter().toSeconds()));
        }
        return headers;
    }

    private static String challenge(ErrorCode errorCode) {
        return errorCode == ErrorCode.TOKEN_INVALID
            ? "Bearer realm=\"aether\", error=\"invalid_token\""
            : "Bearer realm=\"aether\"";
    }

    // ---- validation / parsing ----

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Object> handleApi(ApiException exception) {
        return respond(exception);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthentication(AuthenticationException exception) {
        return respond(new ApiException(ErrorCode.UNAUTHENTICATED, "Authentication is required."));
    }

    // ---- Method Security ----
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException exception) {
        return respond(new ApiException(ErrorCode.ACCESS_DENIED,
            "You do not have permission to perform this action."));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<Map<String, String>> errors = exception.getBindingResult().getFieldErrors().stream()
            .map(fieldError -> Map.of("field", fieldError.getField(),
                "message", Objects.toString(fieldError.getDefaultMessage(), "invalid")))
            .toList();
        ProblemDetail problemDetail = problem(ErrorCode.VALIDATION_FAILED, "One or more fields are invalid.");
        problemDetail.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problemDetail);
    }

    // ---- Persistence Layer ----

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException exception,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        return ResponseEntity.badRequest()
            .body(problem(ErrorCode.VALIDATION_FAILED, "One or more parameters are invalid."));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException exception) {
        return ResponseEntity.badRequest()
            .body(problem(ErrorCode.VALIDATION_FAILED, "One or more parameters are invalid."));
    }

    // ---- Last Resort ----

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        return ResponseEntity.badRequest()
            .body(problem(ErrorCode.MALFORMED_REQUEST, "Request body is missing or malformed."));
    }

    // ---- Helpers ----

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrity(DataIntegrityViolationException exception) {
        log.warn("Data integrity violation: {}", exception.getMostSpecificCause().getMessage());
        return respond(new ApiException(ErrorCode.CONFLICT, "The request conflicts with existing data."));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Object> handleOptimisticLock(OptimisticLockingFailureException exception) {
        return respond(new ApiException(ErrorCode.CONFLICT,
            "The resource was modified concurrently. Reload and retry."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception exception) {
        log.error("Unhandled exception", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(problem(ErrorCode.INTERNAL_ERROR, "An unexpected error occurred."));
    }

    private ResponseEntity<Object> respond(ApiException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        logApi(exception);
        ProblemDetail problemDetail = problem(errorCode, exception.getMessage());
        exception.getExtensions().forEach(problemDetail::setProperty);
        return ResponseEntity.status(errorCode.getStatus()).headers(headersFor(exception)).body(problemDetail);
    }

    private void logApi(ApiException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        if (errorCode.getStatus().is5xxServerError()) {
            log.error("API error {}", errorCode, exception);
        } else if (errorCode == ErrorCode.REFRESH_TOKEN_REUSED) {
            log.warn("Refresh token reuse detected");   // security event
        } else {
            log.debug("API error {}: {}", errorCode, exception.getMessage());
        }
    }
}
