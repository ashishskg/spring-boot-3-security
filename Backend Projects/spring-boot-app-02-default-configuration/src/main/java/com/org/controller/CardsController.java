package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes card-related endpoints.
 *
 * <p>This controller is used by the security configuration to demonstrate endpoint authorization.
 */
@RestController
public class CardsController {

    /**
     * Returns card details for the currently authenticated user.
     *
     * @return card details
     */
    @GetMapping("/myCards")
    public String getCardDetails() {
        return "Here are the Card details from the DB";
    }
}
