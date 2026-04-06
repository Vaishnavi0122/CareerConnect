package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.DashboardSummary;
import com.jobportal.jobportal.service.DashboardService;
import com.jobportal.jobportal.service.SessionAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final SessionAuthService sessionAuthService;

    public DashboardController(DashboardService dashboardService, SessionAuthService sessionAuthService) {
        this.dashboardService = dashboardService;
        this.sessionAuthService = sessionAuthService;
    }

    @GetMapping("/summary")
    public DashboardSummary getSummary(HttpSession session, HttpServletRequest request) {
        return dashboardService.getSummary(sessionAuthService.requireAuthenticatedUser(session, request));
    }
}
