package com.org.config.prod;


import com.org.exceptionhandling.CustomAccessDeniedHandler;
import com.org.exceptionhandling.CustomBasicAuthenticationEntryPoint;
import com.org.filter.CsrfCookieFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

/**
 * Spring Security configuration for the authorization module (production profile).
 *
 * <p>This configuration is active when the {@code prod} profile is enabled.
 * It demonstrates CORS/CSRF handling and HTTP endpoint authorization.
 */
@Configuration
@Profile("prod")
public class SecurityConfigProd {

    /**
     * Configures the Spring Security filter chain for HTTP requests.
     *
     * @param http the {@link org.springframework.security.config.annotation.web.builders.HttpSecurity} to configure
     * @return the configured {@link org.springframework.security.web.SecurityFilterChain}
     * @throws Exception if configuration fails
     */
    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {

        CsrfTokenRequestAttributeHandler csrfTokenRequestAttributeHandler = new CsrfTokenRequestAttributeHandler();

        http

                // .redirectToHttps(Customizer.withDefaults())

                // Session fixation protection to change session ID on authentication
//                .sessionManagement(smc -> smc
//                        .sessionFixation(SessionManagementConfigurer.SessionFixationConfigurer::changeSessionId)
//                        .invalidSessionUrl("/invalidSession").maximumSessions(1).maxSessionsPreventsLogin(true))

                .securityContext(contextConfig -> contextConfig.requireExplicitSave(false))
                .sessionManagement(sessionConfig -> sessionConfig.sessionCreationPolicy(SessionCreationPolicy.ALWAYS))

                .cors(corsConfig -> corsConfig.configurationSource(new CorsConfigurationSource() {
                    @Override
                    public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                        CorsConfiguration config = new CorsConfiguration();
                        config.setAllowedOrigins(List.of("http://localhost:4200"));
                        config.setAllowedMethods(List.of("*"));
                        config.setAllowCredentials(true);
                        config.setAllowedHeaders(List.of("*"));
                        config.setMaxAge(3600L);
                        return config;
                    }
                }))

                // CSRF Attack Handling
                .csrf(csrfConfig -> csrfConfig.csrfTokenRequestHandler(csrfTokenRequestAttributeHandler)
                        .ignoringRequestMatchers("/contact", "/register") // CSRF Ignored Endpoints
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)


//                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests((requests) ->
                        requests
                                .requestMatchers("/myAccount", "/myBalance", "/myLoans", "myCards", "/user").authenticated()
                                .requestMatchers("/notices", "/contact", "/error", "/register", "/invalidSession").permitAll()
                );
        // http.formLogin(AbstractHttpConfigurer::disable);
        http.formLogin(Customizer.withDefaults());
//        http.httpBasic(Customizer.withDefaults());
        http.httpBasic(httpBasic -> httpBasic.authenticationEntryPoint(new CustomBasicAuthenticationEntryPoint()));
        // To handle the exception globally for all the endpoints.
//        http.exceptionHandling(exceptionHandling ->
//                exceptionHandling.authenticationEntryPoint(new CustomBasicAuthenticationEntryPoint()));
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

//    @Bean
//    public CompromisedPasswordChecker compromisedPasswordChecker() {
//        return new HaveIBeenPwnedRestApiPasswordChecker();
//    }

}
