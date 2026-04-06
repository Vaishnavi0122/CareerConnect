package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.JobRequest;
import com.jobportal.jobportal.dto.JobResponse;
import com.jobportal.jobportal.model.UserRole;
import com.jobportal.jobportal.service.JobService;
import com.jobportal.jobportal.service.SessionAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final SessionAuthService sessionAuthService;

    public JobController(JobService jobService, SessionAuthService sessionAuthService) {
        this.jobService = jobService;
        this.sessionAuthService = sessionAuthService;
    }

    @GetMapping
    public List<JobResponse> getJobs(@RequestParam(required = false) String search, HttpSession session, HttpServletRequest request) {
        return jobService.getAllJobs(search, sessionAuthService.requireAuthenticatedUser(session, request));
    }

    @GetMapping("/active")
    public List<JobResponse> getActiveJobs(HttpSession session, HttpServletRequest request) {
        sessionAuthService.requireAuthenticatedUser(session, request);
        return jobService.getActiveJobs();
    }

    @GetMapping("/{id}")
    public JobResponse getJobById(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        return jobService.getJobById(id, sessionAuthService.requireAuthenticatedUser(session, request));
    }

    @PostMapping
    public JobResponse createJob(@Valid @RequestBody JobRequest request, HttpSession session, HttpServletRequest servletRequest) {
        return jobService.createJob(request, sessionAuthService.requireRole(session, servletRequest, UserRole.EMPLOYER));
    }

    @PutMapping("/{id}")
    public JobResponse updateJob(@PathVariable Long id, @Valid @RequestBody JobRequest request, HttpSession session, HttpServletRequest servletRequest) {
        return jobService.updateJob(id, request, sessionAuthService.requireRole(session, servletRequest, UserRole.EMPLOYER));
    }

    @DeleteMapping("/{id}")
    public void deleteJob(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        jobService.deleteJob(id, sessionAuthService.requireRole(session, request, UserRole.EMPLOYER));
    }
}
