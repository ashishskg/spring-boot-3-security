package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes account-related endpoints.
 *
 * <p>Key annotations used:
 *
 * <p><b>{@code @RestController}</b>: Marks this class as a web component that handles HTTP requests and
 * writes method return values directly to the HTTP response body (equivalent to
 * {@code @Controller + @ResponseBody}).
 *
 * <p><b>{@code @GetMapping}</b>: Maps an HTTP GET request to a handler method.
 */
@RestController
public class AccountController {

    /**
     * Returns the account details for the currently authenticated user.
     *
     * <p>In this training/demo module this method returns a static String, but in a real application
     * it would typically delegate to a service and load data from a persistence layer.
     *
     * @return account details
     */
    @GetMapping("/myAccount")
    public String getAccountDetails() {
        return "Here are the account details from the DB";
    }


}
