package com.org.filter;

import jakarta.servlet.*;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * Servlet {@link jakarta.servlet.Filter} that logs a message when the request passes through.
 *
 * <p>In this codebase it is typically registered <b>at</b>
 * {@link org.springframework.security.web.authentication.www.BasicAuthenticationFilter} to
 * demonstrate how filter ordering affects what information is available.
 */
@Slf4j
public class AuthoritiesLoggingAtFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        log.info("Authentication Validation is in progress");
        chain.doFilter(request, response);
    }
}
