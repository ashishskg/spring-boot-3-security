package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes balance-related endpoints.
 *
 * <p>This controller is meant to demonstrate secured vs public endpoints when used together with
 * Spring Security configuration.
 */
@RestController
public class BalanceController {

    /**
     * Returns balance details for the currently authenticated user.
     *
     * @return balance details
     */
    @GetMapping("/myBalance")
    public String getBalanceDetails() {
        return "Here are the Balance details from the DB";
    }
}
