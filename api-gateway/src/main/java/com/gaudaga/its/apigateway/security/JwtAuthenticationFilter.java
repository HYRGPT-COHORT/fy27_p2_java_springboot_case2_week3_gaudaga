package com.gaudaga.its.apigateway.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles JwtAuthenticationFilter responsibilities.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(JwtService jwtService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (HttpMethod.OPTIONS.matches(request.getMethod()) || isPublicEndpoint(request) || isFrameworkEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            writeUnauthorizedResponse(response, "Missing or invalid Authorization header");
            return;
        }

        String token = authorizationHeader.substring(BEARER_PREFIX.length());

        Claims claims;
        try {
            claims = jwtService.extractClaims(token);
        } catch (JwtException | IllegalArgumentException ex) {
            writeUnauthorizedResponse(response, "Invalid or expired JWT token");
            return;
        }

        Object userId = claims.get("userId");
        String role = claims.get("role", String.class);
        String email = claims.get("email", String.class);

        if (userId == null || role == null || role.isBlank() || email == null || email.isBlank()) {
            writeUnauthorizedResponse(response, "JWT token is missing required claims");
            return;
        }

        Map<String, String> forwardedHeaders = Map.of(
                "X-User-Id", String.valueOf(userId),
                "X-User-Role", role,
                "X-User-Email", email
        );

        filterChain.doFilter(new AuthenticatedUserRequestWrapper(request, forwardedHeaders), response);
    }

    private boolean isPublicEndpoint(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();

        return HttpMethod.POST.matches(method)
                && ("/api/users".equals(path)
                || "/api/users/".equals(path)
                || "/api/users/login".equals(path)
                || "/api/users/login/".equals(path));
    }

    private boolean isFrameworkEndpoint(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "/error".equals(path);
    }

    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        errorResponse.put("error", "Unauthorized");
        errorResponse.put("message", message);
        errorResponse.put("timestamp", LocalDateTime.now());

        objectMapper.writeValue(response.getWriter(), errorResponse);
    }
}
