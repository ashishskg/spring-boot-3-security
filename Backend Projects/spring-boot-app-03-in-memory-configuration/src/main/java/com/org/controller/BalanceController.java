package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes balance-related endpoints.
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
