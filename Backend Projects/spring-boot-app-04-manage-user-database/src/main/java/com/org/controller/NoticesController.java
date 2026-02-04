package com.org.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes public notice endpoints.
 */
@RestController
public class NoticesController {

    /**
     * Returns public notices.
     *
     * @return notices
     */
    @GetMapping("/notices")
    public String getNotices() {
        return "Here are the notices details from the DB";
    }
}
