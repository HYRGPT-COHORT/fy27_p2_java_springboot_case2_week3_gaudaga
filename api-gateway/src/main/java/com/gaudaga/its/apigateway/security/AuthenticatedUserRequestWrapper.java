package com.gaudaga.its.apigateway.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Vector;

/**
 * Handles AuthenticatedUserRequestWrapper responsibilities.
 */
public class AuthenticatedUserRequestWrapper extends HttpServletRequestWrapper {

    private final Map<String, String> additionalHeaders;

    public AuthenticatedUserRequestWrapper(HttpServletRequest request, Map<String, String> additionalHeaders) {
        super(request);
        this.additionalHeaders = new LinkedHashMap<>(additionalHeaders);
    }

    @Override
    public String getHeader(String name) {
        String headerValue = additionalHeaders.get(name);
        return headerValue != null ? headerValue : super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        String headerValue = additionalHeaders.get(name);
        if (headerValue != null) {
            return Collections.enumeration(Collections.singletonList(headerValue));
        }
        return super.getHeaders(name);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        Vector<String> headerNames = Collections.list(super.getHeaderNames()).stream()
                .collect(Vector::new, Vector::add, Vector::addAll);
        additionalHeaders.keySet().forEach(headerName -> {
            if (!headerNames.contains(headerName)) {
                headerNames.add(headerName);
            }
        });
        return headerNames.elements();
    }
}
