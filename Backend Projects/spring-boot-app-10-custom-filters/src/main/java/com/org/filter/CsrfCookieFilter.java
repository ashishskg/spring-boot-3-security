package com.org.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Spring {@link org.springframework.web.filter.OncePerRequestFilter} that triggers CSRF token
 * generation and exposure.
 *
 * <p>When using {@link org.springframework.security.web.csrf.CookieCsrfTokenRepository}, the CSRF
 * token is created lazily. Reading {@link org.springframework.security.web.csrf.CsrfToken#getToken()}
 * ensures the token is generated so it can be written back to the client (e.g., as a cookie).
 */
public class CsrfCookieFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        csrfToken.getToken();
        filterChain.doFilter(request, response);
    }
}
