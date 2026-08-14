package com.gaudaga.its.apigateway.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles gateway exceptions that should become explicit infrastructure responses.
 */
@RestControllerAdvice
public class GatewayExceptionHandler {

    private static final String NO_INSTANCES_AVAILABLE_PREFIX = "No instances available for ";
    private static final String UNABLE_TO_FIND_INSTANCE_PREFIX = "503 Unable to find instance for ";
    private static final String CONNECTION_REFUSED_TEXT = "Connection refused";
    private static final String CONNECT_FAILED_TEXT = "failed: Connection refused";

    /**
     * Handles load-balancer and service discovery failures that surface as IllegalStateException.
     *
     * @param ex current exception
     * @param request current HTTP request
     * @return 503 response when no target service instance is available
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalStateException(IllegalStateException ex, HttpServletRequest request) {
        if (ex.getMessage() != null && ex.getMessage().startsWith(NO_INSTANCES_AVAILABLE_PREFIX)) {
            String serviceId = ex.getMessage().substring(NO_INSTANCES_AVAILABLE_PREFIX.length()).trim();
            return buildServiceUnavailableResponse(
                    "Service discovery is unavailable or no instance is available for " + serviceId + ".",
                    request
            );
        }

        return buildInternalServerErrorResponse(request);
    }

    /**
     * Handles gateway routing failures when a target instance exists in route config but cannot be reached.
     *
     * @param ex current exception
     * @param request current HTTP request
     * @return 503 response when downstream service is unavailable
     */
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>> handleResourceAccessException(ResourceAccessException ex, HttpServletRequest request) {
        if (containsConnectionRefusedText(ex.getMessage())) {
            return buildServiceUnavailableResponse(
                    "Target service is unavailable or refused the gateway connection.",
                    request
            );
        }

        return buildInternalServerErrorResponse(request);
    }

    /**
     * Handles gateway exceptions that explicitly report no service instance could be resolved.
     *
     * @param ex current exception
     * @param request current HTTP request
     * @return 503 response when service instance lookup fails
     */
    @ExceptionHandler(HttpServerErrorException.class)
    public ResponseEntity<Map<String, Object>> handleHttpServerErrorException(HttpServerErrorException ex, HttpServletRequest request) {
        if (containsUnableToFindInstanceText(ex.getMessage())) {
            String serviceId = extractServiceId(ex.getMessage(), UNABLE_TO_FIND_INSTANCE_PREFIX);
            return buildServiceUnavailableResponse(
                    "Service discovery is unavailable or no instance is available for " + serviceId + ".",
                    request
            );
        }

        return buildInternalServerErrorResponse(request);
    }

    private ResponseEntity<Map<String, Object>> buildServiceUnavailableResponse(String message, HttpServletRequest request) {
        return buildResponse(HttpStatus.SERVICE_UNAVAILABLE, message, request);
    }

    private ResponseEntity<Map<String, Object>> buildInternalServerErrorResponse(HttpServletRequest request) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred in API Gateway.", request);
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message, HttpServletRequest request) {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("status", status.value());
        errorResponse.put("error", status.getReasonPhrase());
        errorResponse.put("message", message);
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("path", request.getRequestURI());

        return ResponseEntity.status(status).body(errorResponse);
    }

    private boolean containsConnectionRefusedText(String message) {
        return message != null
                && (message.contains(CONNECTION_REFUSED_TEXT) || message.contains(CONNECT_FAILED_TEXT));
    }

    private boolean containsUnableToFindInstanceText(String message) {
        return message != null && message.contains(UNABLE_TO_FIND_INSTANCE_PREFIX);
    }

    private String extractServiceId(String message, String prefix) {
        int prefixIndex = message.indexOf(prefix);
        if (prefixIndex < 0) {
            return "the target service";
        }

        String serviceId = message.substring(prefixIndex + prefix.length()).trim();
        return serviceId.isBlank() ? "the target service" : serviceId;
    }
}
