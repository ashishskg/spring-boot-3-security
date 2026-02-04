package com.myorg.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration for the OAuth2 social login module.
 *
 * <p>This module demonstrates enabling OAuth2 login (e.g. GitHub) using Spring Security's OAuth2
 * client support.
 */
@Configuration
public class SecurityConfig {

    /**
     * Configures the Spring Security filter chain for HTTP requests.
     *
     * <p>Enables:
     *
     * <p>- Form login for interactive authentication.
     *
     * <p>- OAuth2 login for social providers (configured via {@link ClientRegistrationRepository}).
     *
     * @param httpSecurity the {@link org.springframework.security.config.annotation.web.builders.HttpSecurity} to configure
     * @return the configured {@link org.springframework.security.web.SecurityFilterChain}
     * @throws Exception if configuration fails
     */
    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity httpSecurity) throws Exception {

        httpSecurity
                .authorizeHttpRequests(authorizeHttpRequest -> authorizeHttpRequest
                        .requestMatchers("/secure").authenticated()
                        .anyRequest().permitAll()
                )
                .formLogin(Customizer.withDefaults())
                .oauth2Login(Customizer.withDefaults());
        return httpSecurity.build();
    }

    /**
     * Registers OAuth2 client registrations used for social login.
     *
     * @return a {@link org.springframework.security.oauth2.client.registration.ClientRegistrationRepository}
     */
    @Bean
    ClientRegistrationRepository clientRegistrationRepository() {
        ClientRegistration githubClientRegistration = githubClientRegistration();
      //  ClientRegistration facebookClientRegistration = facebookClientRegistration();
        return new InMemoryClientRegistrationRepository(githubClientRegistration);
    }

    private ClientRegistration githubClientRegistration() {
        return CommonOAuth2Provider.GITHUB.getBuilder("github")
                .clientId("Ov23li34LmDMnd8I2x1F")
                .clientSecret("39aff8ac4c9db7d6b79a7d9a6e13d5cb7e1f7159")
                .build();
    }

//    private ClientRegistration facebookClientRegistration() {
//        return CommonOAuth2Provider.FACEBOOK.getBuilder("facebook")
//                .clientId("your-client-id")
//                .clientSecret("your-client-secret")
//                .build();
//    }
}
