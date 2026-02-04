package com.org.config;


import com.org.exceptionhandling.CustomAccessDeniedHandler;
import com.org.exceptionhandling.CustomBasicAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;

/**
 * Spring Security configuration for the Thymeleaf customization module (non-production profile).
 *
 * <p>This configuration demonstrates additional security customization such as:
 *
 * <p>- Session management controls (session fixation protection, invalid session handling, and max sessions).
 *
 * <p>- Custom authentication entry points and access denied handlers.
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
     * @param http the {@link org.springframework.security.config.annotation.web.builders.HttpSecurity} to configure
     * @return the configured {@link org.springframework.security.web.SecurityFilterChain}
     * @throws Exception if configuration fails
     */
    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        // disable https and use only http for non-prod profile
        // http.redirectToHttps(Customizer.withDefaults())

        http
                // Set Maximum sessions to 1 and redirect to invalidSession URL if session is invalid
                // Session fixation protection to change session ID on authentication
                .sessionManagement(smc -> smc
                        .sessionFixation(SessionManagementConfigurer.SessionFixationConfigurer::changeSessionId)
                        .invalidSessionUrl("/invalidSession").maximumSessions(1).maxSessionsPreventsLogin(true))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests((requests) ->
                        requests
                                .requestMatchers("/myAccount", "/myBalance", "/myLoans", "myCards").authenticated()
                                .requestMatchers("/notices", "/contact", "/error", "/register", "/invalidSession").permitAll()
                );
        // http.formLogin(AbstractHttpConfigurer::disable);
        http.formLogin(Customizer.withDefaults());
//        http.httpBasic(Customizer.withDefaults());
        http.httpBasic(httpBasic -> httpBasic.authenticationEntryPoint(new CustomBasicAuthenticationEntryPoint()));
        // To handle the exception globally for all the endpoints.
        http.exceptionHandling(exceptionHandling ->
                exceptionHandling.authenticationEntryPoint(new CustomBasicAuthenticationEntryPoint()));
        http.exceptionHandling(exceptionHandling ->
                exceptionHandling.accessDeniedHandler(new CustomAccessDeniedHandler()));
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
