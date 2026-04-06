package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.ApplicationRequest;
import com.jobportal.jobportal.dto.ApplicationResponse;
import com.jobportal.jobportal.model.ApplicationStatus;
import com.jobportal.jobportal.model.Job;
import com.jobportal.jobportal.model.JobApplication;
import com.jobportal.jobportal.model.UserAccount;
import com.jobportal.jobportal.model.UserRole;
import com.jobportal.jobportal.repository.ApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobService jobService;

    public ApplicationService(ApplicationRepository applicationRepository, JobService jobService) {
        this.applicationRepository = applicationRepository;
        this.jobService = jobService;
    }

    public List<ApplicationResponse> getApplicationsForUser(UserAccount user) {
        List<JobApplication> applications = user.getRole() == UserRole.EMPLOYER
                ? applicationRepository.findByJob_PostedByOrderByApplicationDateDesc(user)
                : applicationRepository.findByApplicantOrderByApplicationDateDesc(user);

        return applications.stream()
                .map(this::toResponse)
                .toList();
    }

    public ApplicationResponse createApplication(ApplicationRequest request, UserAccount applicant) {
        Job job = jobService.findJobEntity(request.jobId());
        if (!job.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This job is no longer accepting applications");
        }

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicant(applicant);
        application.setApplicantName(applicant.getFullName());
        application.setEmail(applicant.getEmail());
        application.setPhone(request.phone());
        application.setResumeLink(request.resumeLink());
        application.setCoverLetter(request.coverLetter());
        application.setStatus(ApplicationStatus.APPLIED);
        application.setApplicationDate(LocalDate.now());
        return toResponse(applicationRepository.save(application));
    }

    public ApplicationResponse getApplicationById(Long id, UserAccount user) {
        JobApplication application = findApplicationEntity(id);
        verifyApplicationAccess(application, user);
        return toResponse(application);
    }

    public ApplicationResponse updateStatus(Long id, com.jobportal.jobportal.dto.ApplicationStatusUpdateRequest request, UserAccount employer) {
        JobApplication application = findApplicationEntity(id);
        verifyEmployerOwnership(application, employer);
        application.setStatus(request.status());
        application.setInterviewScheduledAt(request.interviewScheduledAt());
        application.setInterviewMode(blankToNull(request.interviewMode()));
        application.setInterviewLetter(blankToNull(request.interviewLetter()));
        application.setOfferLetter(blankToNull(request.offerLetter()));
        application.setRejectionLetter(blankToNull(request.rejectionLetter()));

        if (request.status() == ApplicationStatus.INTERVIEW_SCHEDULED && application.getInterviewScheduledAt() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please provide the interview date and time");
        }
        if (request.status() == ApplicationStatus.INTERVIEW_SCHEDULED && application.getInterviewLetter() == null) {
            application.setInterviewLetter(buildInterviewLetter(application));
        }
        if (request.status() == ApplicationStatus.REJECTED && application.getRejectionLetter() == null) {
            application.setRejectionLetter("Thank you for your interest. We encourage you to apply again in the future.");
        }
        if (request.status() == ApplicationStatus.OFFER_SENT && application.getOfferLetter() == null) {
            application.setOfferLetter("We are pleased to offer you this opportunity. Please review the terms and respond with your acceptance.");
        }
        return toResponse(applicationRepository.save(application));
    }

    public void deleteApplication(Long id, UserAccount applicant) {
        JobApplication application = findApplicationEntity(id);
        if (!application.getApplicant().getId().equals(applicant.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own applications");
        }
        applicationRepository.delete(application);
    }

    public long countAllApplications() {
        return applicationRepository.count();
    }

    public long countByStatus(ApplicationStatus status) {
        return applicationRepository.countByStatus(status);
    }

    public long countForApplicant(UserAccount applicant) {
        return applicationRepository.countByApplicant(applicant);
    }

    public long countForApplicantByStatus(UserAccount applicant, ApplicationStatus status) {
        return applicationRepository.countByApplicantAndStatus(applicant, status);
    }

    public long countForEmployer(UserAccount employer) {
        return applicationRepository.countByJob_PostedBy(employer);
    }

    public long countForEmployerByStatus(UserAccount employer, ApplicationStatus status) {
        return applicationRepository.countByJob_PostedByAndStatus(employer, status);
    }

    private ApplicationResponse toResponse(JobApplication application) {
        return new ApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompany(),
                application.getApplicantName(),
                application.getEmail(),
                application.getPhone(),
                application.getResumeLink(),
                application.getCoverLetter(),
                application.getStatus(),
                application.getApplicationDate(),
                application.getInterviewScheduledAt(),
                application.getInterviewMode(),
                application.getInterviewLetter(),
                application.getOfferLetter(),
                application.getRejectionLetter()
        );
    }

    private JobApplication findApplicationEntity(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    private void verifyApplicationAccess(JobApplication application, UserAccount user) {
        if (user.getRole() == UserRole.EMPLOYER) {
            verifyEmployerOwnership(application, user);
            return;
        }

        if (!application.getApplicant().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own applications");
        }
    }

    private void verifyEmployerOwnership(JobApplication application, UserAccount employer) {
        if (!application.getJob().getPostedBy().getId().equals(employer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update applications for your own jobs");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String buildInterviewLetter(JobApplication application) {
        String formattedTime = application.getInterviewScheduledAt()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        String mode = application.getInterviewMode() == null ? "Interview details will be shared shortly" : application.getInterviewMode();
        return "Your interview for the role of " + application.getJob().getTitle()
                + " has been scheduled for " + formattedTime
                + ". Mode/Location: " + mode
                + ". Please be available and join on time.";
    }
}
