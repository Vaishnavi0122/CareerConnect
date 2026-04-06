package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.DashboardSummary;
import com.jobportal.jobportal.model.ApplicationStatus;
import com.jobportal.jobportal.model.UserAccount;
import com.jobportal.jobportal.model.UserRole;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final JobService jobService;
    private final ApplicationService applicationService;

    public DashboardService(JobService jobService, ApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    public DashboardSummary getSummary(UserAccount user) {
        if (user.getRole() == UserRole.APPLICANT) {
            return new DashboardSummary(
                    jobService.countActiveJobs(),
                    jobService.countActiveJobs(),
                    applicationService.countForApplicant(user),
                    applicationService.countForApplicantByStatus(user, ApplicationStatus.INTERVIEW_SCHEDULED),
                    applicationService.countForApplicantByStatus(user, ApplicationStatus.INTERVIEW_COMPLETED),
                    applicationService.countForApplicantByStatus(user, ApplicationStatus.OFFER_SENT)
            );
        }

        return new DashboardSummary(
                jobService.countAllJobs(),
                jobService.countActiveJobs(),
                applicationService.countForEmployer(user),
                applicationService.countForEmployerByStatus(user, ApplicationStatus.INTERVIEW_SCHEDULED),
                applicationService.countForEmployerByStatus(user, ApplicationStatus.INTERVIEW_COMPLETED),
                applicationService.countForEmployerByStatus(user, ApplicationStatus.OFFER_SENT)
        );
    }
}
