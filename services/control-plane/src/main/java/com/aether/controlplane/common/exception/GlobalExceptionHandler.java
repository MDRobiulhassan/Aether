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

    private static ProblemDetail buildProblemDetail(ErrorCode errorCode, String detail) {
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

    private static HttpHeaders buildResponseHeaders(ApiException exception) {
        HttpHeaders headers = new HttpHeaders();
        ErrorCode errorCode = exception.getErrorCode();
        if (errorCode.getStatus() == HttpStatus.UNAUTHORIZED) {
            headers.set(HttpHeaders.WWW_AUTHENTICATE, buildAuthenticationChallenge(errorCode));
        }
        if (exception instanceof TooManyRequestsException rateLimitException) {
            headers.set(HttpHeaders.RETRY_AFTER, String.valueOf(rateLimitException.getRetryAfter().toSeconds()));
        }
        return headers;
    }

    private static String buildAuthenticationChallenge(ErrorCode errorCode) {
        return errorCode == ErrorCode.TOKEN_INVALID
            ? "Bearer realm=\"aether\", error=\"invalid_token\""
            : "Bearer realm=\"aether\"";
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Object> handleApiException(ApiException exception) {
        return buildErrorResponse(exception);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(AuthenticationException exception) {
        return buildErrorResponse(new ApiException(ErrorCode.UNAUTHENTICATED, "Authentication is required."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDeniedException(AccessDeniedException exception) {
        return buildErrorResponse(new ApiException(ErrorCode.ACCESS_DENIED,
            "You do not have permission to perform this action."));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<Map<String, String>> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
            .map(fieldError -> Map.of("field", fieldError.getField(),
                "message", Objects.toString(fieldError.getDefaultMessage(), "invalid")))
            .toList();
        ProblemDetail problemDetail =
            buildProblemDetail(ErrorCode.VALIDATION_FAILED, "One or more fields are invalid.");
        problemDetail.setProperty("errors", fieldErrors);
        return ResponseEntity.badRequest().body(problemDetail);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException exception,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        return buildBadRequest(ErrorCode.VALIDATION_FAILED, "One or more parameters are invalid.");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolationException(ConstraintViolationException exception) {
        return buildBadRequest(ErrorCode.VALIDATION_FAILED, "One or more parameters are invalid.");
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        return buildBadRequest(ErrorCode.MALFORMED_REQUEST, "Request body is missing or malformed.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        log.warn("Data integrity violation: {}", exception.getMostSpecificCause().getMessage());
        return buildErrorResponse(new ApiException(ErrorCode.CONFLICT, "The request conflicts with existing data."));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Object> handleOptimisticLockFailure(OptimisticLockingFailureException exception) {
        return buildErrorResponse(new ApiException(ErrorCode.CONFLICT,
            "The resource was modified concurrently. Reload and retry."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedException(Exception exception) {
        log.error("Unhandled exception", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(buildProblemDetail(ErrorCode.INTERNAL_ERROR, "An unexpected error occurred."));
    }

    private ResponseEntity<Object> buildBadRequest(ErrorCode errorCode, String detail) {
        return ResponseEntity.badRequest().body(buildProblemDetail(errorCode, detail));
    }

    private ResponseEntity<Object> buildErrorResponse(ApiException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        logApiException(exception);
        ProblemDetail problemDetail = buildProblemDetail(errorCode, exception.getMessage());
        exception.getExtensions().forEach(problemDetail::setProperty);
        return ResponseEntity.status(errorCode.getStatus())
            .headers(buildResponseHeaders(exception))
            .body(problemDetail);
    }

    private void logApiException(ApiException exception) {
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
