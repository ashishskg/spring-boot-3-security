package com.org.exceptionhandling;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Custom {@link org.springframework.security.web.AuthenticationEntryPoint} used to handle
 * authentication failures.
 *
 * <p>This component is invoked when an unauthenticated user attempts to access a protected resource
 * (e.g. due to missing/invalid credentials). It writes a JSON response and sets the HTTP status to
 * {@code 401 Unauthorized}.
 */
public class CustomBasicAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {

        LocalDateTime currentTimeStamp = LocalDateTime.now();
        String path = request.getRequestURI();
        String message = (authException != null && authException.getMessage() != null) ? authException.getMessage() : "UnAuthorized";

        response.setHeader("Custom-denied-reason", "Authorization failed");
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json;charset=UTF-8");
        String jsonResponse =
                String.format("{\"timestamp\": \"%s\", \"status\": %d, \"error\": \"%s\", \"message\": \"%s\", \"path\": \"%s\"}",
                        currentTimeStamp, HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                        message, path);
        response.getWriter().write(jsonResponse);
    }
}

