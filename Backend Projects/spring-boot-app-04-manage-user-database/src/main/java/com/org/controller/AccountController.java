package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes account-related endpoints.
 */
@RestController
public class AccountController {

    /**
     * Returns the account details for the currently authenticated user.
     *
     * @return account details
     */
    @GetMapping("/myAccount")
    public String getAccountDetails() {
        return "Here are the account details from the DB";
    }


}
