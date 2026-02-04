package com.org.config;

import lombok.experimental.WithBy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;

/**
 * Spring Security configuration for the "in-memory authentication" module.
 *
 * <p>This configuration demonstrates:
 *
 * <p>- URL authorization using {@link org.springframework.security.web.SecurityFilterChain}.
 *
 * <p>- An in-memory {@link org.springframework.security.core.userdetails.UserDetailsService} using
 * {@link org.springframework.security.provisioning.InMemoryUserDetailsManager}.
 *
 * <p>- Password encoding via a delegating encoder (supports multiple encoding formats).
 *
 * <p>- A {@link org.springframework.security.authentication.password.CompromisedPasswordChecker}
 * backed by the Have I Been Pwned API.
 *
 * <p>Key annotations used:
 *
 * <p><b>{@code @Configuration}</b>: Marks this class as a bean definition source.
 *
 * <p><b>{@code @Bean}</b>: Exposes Spring-managed beans for security infrastructure.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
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

    /**
     * Creates an in-memory {@link org.springframework.security.core.userdetails.UserDetailsService}.
     *
     * <p>This is useful for demos and local development because it avoids database setup.
     * In production, user details are commonly loaded from a database/LDAP/IdP.
     *
     * @return an in-memory user details service
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user =  User.withUsername("user").password("{noop}userwelove@12345").authorities("read").build();
        // Bcrypt password for 'admin' is 'userwelove@12345'
        UserDetails admin =  User.withUsername("admin").password("{bcrypt}$2a$12$ymu0SGmWULXzpsAhXOQE8eTWVoudpMFQbE86O/d8rYT73Xi7rnb7y").authorities("admin").build();

        return new InMemoryUserDetailsManager(user, admin);
    }

    /**
     * PasswordEncoder bean that uses DelegatingPasswordEncoder to support multiple encoding formats.
     * This allows for flexibility in password storage and verification.
     * The default encoding is bcrypt, but it can also handle noop, pbkdf2, scrypt, and sha256.
     * @return PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /**
     * Checks whether a password is known to be compromised.
     *
     * <p>The provided implementation calls the "Have I Been Pwned" API (k-anonymity model) to
     * detect passwords that appear in known breaches.
     *
     * @return a compromised password checker
     */
    @Bean
    public CompromisedPasswordChecker compromisedPasswordChecker() {
        return new HaveIBeenPwnedRestApiPasswordChecker();
    }

}
