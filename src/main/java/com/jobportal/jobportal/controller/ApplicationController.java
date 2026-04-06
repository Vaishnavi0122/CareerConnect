package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.ApplicationRequest;
import com.jobportal.jobportal.dto.ApplicationResponse;
import com.jobportal.jobportal.dto.ApplicationStatusUpdateRequest;
import com.jobportal.jobportal.service.ApplicationService;
import com.jobportal.jobportal.service.SessionAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final SessionAuthService sessionAuthService;

    public ApplicationController(ApplicationService applicationService, SessionAuthService sessionAuthService) {
        this.applicationService = applicationService;
        this.sessionAuthService = sessionAuthService;
    }

    @GetMapping
    public List<ApplicationResponse> getApplications(HttpSession session, HttpServletRequest request) {
        return applicationService.getApplicationsForUser(sessionAuthService.requireAuthenticatedUser(session, request));
    }

    @GetMapping("/{id}")
    public ApplicationResponse getApplication(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        return applicationService.getApplicationById(id, sessionAuthService.requireAuthenticatedUser(session, request));
    }

    @PostMapping
    public ApplicationResponse createApplication(@Valid @RequestBody ApplicationRequest request, HttpSession session, HttpServletRequest servletRequest) {
        return applicationService.createApplication(request, sessionAuthService.requireRole(session, servletRequest, com.jobportal.jobportal.model.UserRole.APPLICANT));
    }

    @PutMapping("/{id}/status")
    public ApplicationResponse updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody ApplicationStatusUpdateRequest request,
                                            HttpSession session,
                                            HttpServletRequest servletRequest) {
        return applicationService.updateStatus(id, request,
                sessionAuthService.requireRole(session, servletRequest, com.jobportal.jobportal.model.UserRole.EMPLOYER));
    }

    @DeleteMapping("/{id}")
    public void deleteApplication(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        applicationService.deleteApplication(id,
                sessionAuthService.requireRole(session, request, com.jobportal.jobportal.model.UserRole.APPLICANT));
    }
}
