package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes contact/inquiry endpoints.
 */
@RestController
public class ContactController {

    /**
     * Accepts (demo) contact inquiry details.
     *
     * @return confirmation message
     */
    @GetMapping("/contact")
    public String saveContactInquiryDetails() {
        return "Inquiry details are saved to the DB";
    }
}
