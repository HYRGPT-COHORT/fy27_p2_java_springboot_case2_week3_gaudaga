package com.gaudaga.its.apigateway.error;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

/**
 * Customizes default Spring Boot error attributes for api-gateway.
 */
@Component
public class GatewayErrorAttributes extends DefaultErrorAttributes {

    private static final String NO_INSTANCES_AVAILABLE_PREFIX = "No instances available for ";
    private static final String UNABLE_TO_FIND_INSTANCE_PREFIX = "503 Unable to find instance for ";
    private static final String CONNECTION_REFUSED_TEXT = "Connection refused";
    private static final String CONNECT_FAILED_TEXT = "failed: Connection refused";

    @Override
    public Map<String, @Nullable Object> getErrorAttributes(WebRequest webRequest, ErrorAttributeOptions options) {
        Map<String, @Nullable Object> errorAttributes = super.getErrorAttributes(webRequest, options);
        Object statusValue = errorAttributes.get("status");
        Object pathValue = errorAttributes.get("path");
        Throwable error = getError(webRequest);

        if (isServiceDiscoveryUnavailable(error)) {
            errorAttributes.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
            errorAttributes.put("error", HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase());
            errorAttributes.put("message", buildServiceUnavailableMessage(error));
            errorAttributes.remove("trace");
            errorAttributes.remove("exception");
            return errorAttributes;
        }

        if (statusValue instanceof Integer statusCode && statusCode == HttpStatus.NOT_FOUND.value() && pathValue instanceof String path) {
            errorAttributes.put("message", "No route found for " + path);
        }

        return errorAttributes;
    }

    private boolean isServiceDiscoveryUnavailable(Throwable error) {
        if (error instanceof IllegalStateException
                && error.getMessage() != null
                && error.getMessage().startsWith(NO_INSTANCES_AVAILABLE_PREFIX)) {
            return true;
        }

        if (error instanceof HttpServerErrorException
                && error.getMessage() != null
                && error.getMessage().contains(UNABLE_TO_FIND_INSTANCE_PREFIX)) {
            return true;
        }

        Throwable current = error;
        while (current != null) {
            if (current instanceof ResourceAccessException && containsConnectionRefusedText(current.getMessage())) {
                return true;
            }

            if (current instanceof HttpServerErrorException
                    && current.getMessage() != null
                    && current.getMessage().contains(UNABLE_TO_FIND_INSTANCE_PREFIX)) {
                return true;
            }

            String message = current.getMessage();
            if (containsConnectionRefusedText(message) || containsUnableToFindInstanceText(message)) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }

    private String buildServiceUnavailableMessage(Throwable error) {
        String message = error.getMessage();
        if (message != null && message.startsWith(NO_INSTANCES_AVAILABLE_PREFIX)) {
            String serviceId = message.substring(NO_INSTANCES_AVAILABLE_PREFIX.length()).trim();
            return "Service discovery is unavailable or no instance is available for " + serviceId + ".";
        }

        if (containsUnableToFindInstanceText(message)) {
            String serviceId = extractServiceId(message, UNABLE_TO_FIND_INSTANCE_PREFIX);
            return "Service discovery is unavailable or no instance is available for " + serviceId + ".";
        }

        if (containsConnectionRefusedInChain(error)) {
            return "Target service is unavailable or refused the gateway connection.";
        }

        return "Service discovery is unavailable or no target service instance could be found.";
    }

    private boolean containsConnectionRefusedInChain(Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (containsConnectionRefusedText(current.getMessage())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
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
