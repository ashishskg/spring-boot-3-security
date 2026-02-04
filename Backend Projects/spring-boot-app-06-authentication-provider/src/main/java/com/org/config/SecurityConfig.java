package com.org.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;

/**
 * Spring Security configuration for the authentication-provider module (non-production profile).
 *
 * <p>This configuration is active when the {@code prod} profile is NOT enabled.
 * It defines the {@link org.springframework.security.web.SecurityFilterChain} and related security beans.
 *
 * <p>Key annotations used:
 *
 * <p><b>{@code @Profile("!prod")}</b>: Activates this configuration for all profiles except {@code prod}.
 *
 * <p><b>{@code @Configuration}</b>: Marks this class as a source of Spring bean definitions.
 */
@Profile("!prod")
@Configuration
public class SecurityConfig {

    /**
     * Configures the Spring Security filter chain for HTTP requests.
     *
     * <p>This module disables CSRF for simplicity and secures selected endpoints while keeping
     * registration and informational endpoints public.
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
     * @return a compromised password checker backed by Have I Been Pwned
     */
    @Bean
    public CompromisedPasswordChecker compromisedPasswordChecker() {
        return new HaveIBeenPwnedRestApiPasswordChecker();
    }

}
