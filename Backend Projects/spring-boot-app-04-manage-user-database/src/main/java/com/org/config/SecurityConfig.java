package com.org.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;

/**
 * Spring Security configuration for the "manage users in database" module.
 *
 * <p>This module demonstrates:
 *
 * <p>- Securing specific endpoints via a {@link org.springframework.security.web.SecurityFilterChain}.
 *
 * <p>- Allowing unauthenticated registration (e.g. {@code /register}).
 *
 * <p>- Password encoding using a delegating {@link org.springframework.security.crypto.password.PasswordEncoder}.
 *
 * <p>- Optional password compromise checks via {@link org.springframework.security.authentication.password.CompromisedPasswordChecker}.
 */
@Configuration
public class SecurityConfig {

    /**
     * Configures the Spring Security filter chain for HTTP requests.
     *
     * <p>Highlights:
     *
     * <p>- Disables CSRF for simplicity in this module.
     *
     * <p>- Requires authentication for selected endpoints (account/balance/loans/cards).
     *
     * <p>- Permits unauthenticated access to public endpoints like notices, contact, error, and register.
     *
     * @param http the {@link org.springframework.security.config.annotation.web.builders.HttpSecurity} to configure
     * @return the configured {@link org.springframework.security.web.SecurityFilterChain}
     * @throws Exception if configuration fails
     */
    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests((requests) ->
                        requests
                                .requestMatchers("/myAccount", "/myBalance", "/myLoans", "myCards").authenticated()
                                .requestMatchers("/notices", "/contact", "/error", "/register").permitAll()
                );
        // http.formLogin(AbstractHttpConfigurer::disable);
        http.formLogin(Customizer.withDefaults());
        http.httpBasic(Customizer.withDefaults());
        return (SecurityFilterChain) http.build();
    }

//    @Bean
//    public UserDetailsService userDetailsService(DataSource dataSource) {
//        return new JdbcUserDetailsManager(dataSource);
//    }

    /**
     * PasswordEncoder bean that uses DelegatingPasswordEncoder to support multiple encoding formats.
     * This allows for flexibility in password storage and verification.
     * The default encoding is bcrypt, but it can also handle noop, pbkdf2, scrypt, and sha256.
     *
     * @return PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /**
     * Checks whether a password is known to be compromised.
     *
     * <p>The configured implementation queries the Have I Been Pwned service using a k-anonymity model.
     *
     * @return a compromised password checker
     */
    @Bean
    public CompromisedPasswordChecker compromisedPasswordChecker() {
        return new HaveIBeenPwnedRestApiPasswordChecker();
    }

}
