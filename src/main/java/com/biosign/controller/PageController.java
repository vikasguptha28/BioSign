package com.biosign.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.biosign.dto.DashboardDTO;
import com.biosign.service.DashboardService;

@Controller
public class PageController {

    private final DashboardService dashboardService;

    public PageController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    

    @GetMapping("/fingerprint")
    public String fingerprintPage() {
        return "fingerprint";
    }
    @GetMapping("/pdf-sign")
    public String pdfSignPage() {
        return "pdf-sign";
    }
    @GetMapping("/settings")
    public String settings() {
        return "settings";
    }
    @GetMapping("/profile")
    public String profilePage() {
        return "profile";
    }
}