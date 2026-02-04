package com.org.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration for this module.
 *
 * <p>This class is discovered by Spring Boot component scanning because it is annotated with
 * {@link org.springframework.context.annotation.Configuration}. It declares a
 * {@link org.springframework.security.web.SecurityFilterChain} {@link org.springframework.context.annotation.Bean}
 * which becomes the main entry point for configuring HTTP security (authorization rules,
 * login mechanisms, and other web security features).
 *
 * <p>Key annotations used:
 *
 * <p><b>{@code @Configuration}</b>: Marks this class as a source of bean definitions.
 *
 * <p><b>{@code @Bean}</b>: Registers the returned object in the Spring application context.
 */
@Configuration
public class SecurityConfig {

    /**
     * Configures the Spring Security filter chain for HTTP requests.
     *
     * <p>This bean is picked up by Spring Security and defines:
     *
     * <p>- Which endpoints require authentication vs which are publicly accessible.
     *
     * <p>- Which authentication mechanisms are enabled (form login and HTTP Basic in this module).
     *
     * @param http the {@link org.springframework.security.config.annotation.web.builders.HttpSecurity} to configure
     * @return the configured {@link org.springframework.security.web.SecurityFilterChain}
     * @throws Exception if configuration fails
     */
    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
//        http.authorizeHttpRequests((requests) -> requests.anyRequest().permitAll());
//        http.authorizeHttpRequests((requests) -> requests.anyRequest().denyAll());
//        http.authorizeHttpRequests((requests) -> requests.anyRequest().authenticated());
        http.authorizeHttpRequests((requests) ->
                requests
                        .requestMatchers("/myAccount", "/myBalance", "/myLoans", "myCards").authenticated()
                        .requestMatchers("/notices", "/contact", "/error").permitAll()
        );
       // http.formLogin(AbstractHttpConfigurer::disable);
        http.formLogin(Customizer.withDefaults());
        http.httpBasic(Customizer.withDefaults());
        return (SecurityFilterChain)http.build();
    }
}
