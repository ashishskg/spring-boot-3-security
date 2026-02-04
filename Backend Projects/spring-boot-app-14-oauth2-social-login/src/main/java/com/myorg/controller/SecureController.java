package com.myorg.controller;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SecureController {

    @GetMapping("/secure")
    public String securePage(Authentication authentication) {
        if(authentication instanceof UsernamePasswordAuthenticationToken) {
            System.out.println("User is authenticated using username and password");
        } else if(authentication instanceof OAuth2AuthenticationToken){
            System.out.println("User is authenticated using OAuth2");
        }
        return "secure.html";
    }
}
