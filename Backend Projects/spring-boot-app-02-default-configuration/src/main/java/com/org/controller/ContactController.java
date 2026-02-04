package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes contact/inquiry endpoints.
 *
 * <p>In this module, this endpoint is configured as publicly accessible (no authentication
 * required) to demonstrate mixed authorization rules.
 */
@RestController
public class ContactController {

    /**
     * Accepts (demo) contact inquiry details.
     *
     * <p>This sample implementation returns a static response.
     *
     * @return confirmation message
     */
    @GetMapping("/contact")
    public String saveContactInquiryDetails() {
        return "Inquiry details are saved to the DB";
    }
}
