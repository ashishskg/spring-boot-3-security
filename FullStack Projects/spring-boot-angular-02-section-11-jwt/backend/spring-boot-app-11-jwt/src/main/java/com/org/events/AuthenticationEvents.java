package com.org.events;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;


// This AuthenticationEvents class listens for authentication success and failure events in a Spring Security application.
// It uses the @EventListener annotation to define methods that handle these events.
// On a successful authentication, it logs an informational message with the username.
// On a failed authentication, it logs an error message with the username and the reason for the failure.
    
@Component
@Slf4j
public class AuthenticationEvents {

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent successEvent) {
        log.info("Login Successful for the user : {}", successEvent.getAuthentication().getName());
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent failureEvent) {
        log.error("Login failed for the user : {} due to : {}",
                failureEvent.getAuthentication().getName(), failureEvent.getException().getMessage());
    }
}
