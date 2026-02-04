package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes loan-related endpoints.
 */
@RestController
public class LoansController {

    /**
     * Returns loan details for the currently authenticated user.
     *
     * @return loan details
     */
    @GetMapping("/myLoans")
    public String getLoansDetails() {
        return "Here are the Loan details from the DB";
    }
}
