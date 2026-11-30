package com.biosign.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/test")
    public String test() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null) {
            return "Authentication is NULL";
        }

        return "Authenticated user: " + auth.getName();
    }
    @PostMapping("/post")
    public String postTest(Authentication authentication) {
        return "POST authenticated user: " + authentication.getName();
    }
}