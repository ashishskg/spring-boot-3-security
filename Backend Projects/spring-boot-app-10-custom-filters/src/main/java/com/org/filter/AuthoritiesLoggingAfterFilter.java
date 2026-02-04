package com.org.filter;

import jakarta.servlet.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

/**
 * Servlet {@link jakarta.servlet.Filter} that logs the authenticated user's authorities.
 *
 * <p>This filter reads the {@link org.springframework.security.core.Authentication} from
 * {@link org.springframework.security.core.context.SecurityContextHolder}.
 *
 * <p>In this codebase it is typically registered <b>after</b>
 * {@link org.springframework.security.web.authentication.www.BasicAuthenticationFilter} so that
 * the {@link org.springframework.security.core.Authentication} is already established.
 */
@Slf4j
public class AuthoritiesLoggingAfterFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (null != authentication) {
            log.info("User : " + authentication.getName() + " is successfully authenticated and " +
                    " has the authorities : " + authentication.getAuthorities().toString());
        }
        chain.doFilter(request, response);
    }
}
