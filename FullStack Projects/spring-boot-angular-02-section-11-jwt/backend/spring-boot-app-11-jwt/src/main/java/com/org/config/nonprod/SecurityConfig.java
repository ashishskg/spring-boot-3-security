package com.org.config.nonprod;


import com.org.exceptionhandling.CustomAccessDeniedHandler;
import com.org.exceptionhandling.CustomBasicAuthenticationEntryPoint;
import com.org.filter.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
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
 * Spring Security configuration for the JWT module (non-production profile).
 *
 * <p>This configuration demonstrates stateless authentication using JWT, including:
 *
 * <p>- Stateless session creation policy.
 *
 * <p>- JWT generator/validator filters in the filter chain.
 *
 * <p>- A custom {@link org.springframework.security.authentication.AuthenticationManager}.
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

        CsrfTokenRequestAttributeHandler csrfTokenRequestAttributeHandler = new CsrfTokenRequestAttributeHandler();

        http

                // .redirectToHttps(Customizer.withDefaults())

                // Session fixation protection to change session ID on authentication
//                .sessionManagement(smc -> smc
//                        .sessionFixation(SessionManagementConfigurer.SessionFixationConfigurer::changeSessionId)
//                        .invalidSessionUrl("/invalidSession").maximumSessions(1).maxSessionsPreventsLogin(true))

                // JSESSION ID Configuration

                // Security Context Configuration is only needed to generate the JSESSIONID for every request.
                // Since we're using JWT, we comment this code.
//                .securityContext(contextConfig -> contextConfig.requireExplicitSave(false))
                // SessionCreationPolicy.ALWAYS generates JSESSIONID for every request, even if the request is not authenticated.
//                .sessionManagement(sessionConfig -> sessionConfig.sessionCreationPolicy(SessionCreationPolicy.ALWAYS))


                // JWT Configuration
                .sessionManagement(sessionConfig -> sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .cors(corsConfig -> corsConfig.configurationSource(new CorsConfigurationSource() {
                    @Override
                    public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                        CorsConfiguration config = new CorsConfiguration();
                        config.setAllowedOrigins(List.of("http://localhost:4200"));
                        config.setAllowedMethods(List.of("*"));
                        config.setAllowCredentials(true);
                        config.setAllowedHeaders(List.of("*"));
                        // JWT Configuration from Backend To UI
                        config.setExposedHeaders(List.of("Authorization"));
                        config.setMaxAge(3600L);
                        return config;
                    }
                }))

                // CSRF Attack Handling
                .csrf(csrfConfig -> csrfConfig.csrfTokenRequestHandler(csrfTokenRequestAttributeHandler)
                        .ignoringRequestMatchers("/contact", "/register", "/apiLogin")
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))

                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)
                .addFilterBefore(new RequestValidationBeforeFilter(), BasicAuthenticationFilter.class)
                .addFilterAfter(new AuthoritiesLoggingAfterFilter(), BasicAuthenticationFilter.class)
                .addFilterAt(new AuthoritiesLoggingAtFilter(), BasicAuthenticationFilter.class)

                // JWT Configuration
                // JWTTokenGeneratorFilter called after BasicAuthenticationFilter
                .addFilterAfter(new JWTTokenGeneratorFilter(), BasicAuthenticationFilter.class)
                // JWTTokenValidatorFilter called before BasicAuthenticationFilter
                .addFilterBefore(new JWTTokenValidatorFilter(), BasicAuthenticationFilter.class)


                //.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests((requests) ->
                                requests
//                                .requestMatchers("/myAccount").hasAuthority("VIEWACCOUNT")
//                                .requestMatchers("/myBalance").hasAnyAuthority("VIEWACCOUNT", "VIEWBALANCE")
//                                .requestMatchers("/myLoans").hasAuthority("VIEWLOANS")
//                                .requestMatchers("myCards").hasAuthority("VIEWCARDS")
                                        .requestMatchers("/myAccount").hasAnyRole("USER", "ADMIN")
                                        .requestMatchers("/myBalance").hasAnyRole("USER", "ADMIN")
                                        .requestMatchers("/myLoans").hasRole("USER")
                                        .requestMatchers("/myCards").hasRole("USER")
                                        .requestMatchers("/user").authenticated()
                                        .requestMatchers("/notices", "/contact", "/error", "/register", "/invalidSession", "/apiLogin").permitAll()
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

    /**
     * Creates an {@link org.springframework.security.authentication.AuthenticationManager} backed by
     * a custom authentication provider.
     *
     * <p>This bean is used to authenticate user credentials (username/password) and is typically
     * invoked by a login endpoint that issues JWTs.
     *
     * @param userDetailsService service used to load user details
     * @param passwordEncoder encoder used to verify passwords
     * @return an authentication manager
     */
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        CustomUsernamePwdAuthenticationProvider authenticationProvider =
                new CustomUsernamePwdAuthenticationProvider(userDetailsService, passwordEncoder);
        ProviderManager providerManager = new ProviderManager(authenticationProvider);
        providerManager.setEraseCredentialsAfterAuthentication(false);
        return providerManager;
    }
}
