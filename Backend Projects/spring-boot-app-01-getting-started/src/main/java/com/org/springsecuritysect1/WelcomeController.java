package com.org.springsecuritysect1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes a simple welcome endpoint.
 *
 * <p>This controller is used in the getting-started module to validate the application is running
 * and to demonstrate basic request mapping.
 */
@RestController
public class WelcomeController {

    /**
     * Returns a static welcome message.
     *
     * @return welcome message
     */
    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome to Spring Security Application";
    }
}
