package com.biosign.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class VerifyController {

    @GetMapping("/verify")
    public String verifyPage() {

        return "verify";
    }
}