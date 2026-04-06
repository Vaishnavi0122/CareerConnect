package com.jobportal.jobportal.dto;

public record DashboardSummary(
        long totalJobs,
        long activeJobs,
        long totalApplications,
        long interviewsScheduled,
        long interviewsCompleted,
        long offersSent
) {
}
