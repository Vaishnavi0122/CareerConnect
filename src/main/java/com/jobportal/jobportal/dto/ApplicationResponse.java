package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.ApplicationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long jobId,
        String jobTitle,
        String company,
        String applicantName,
        String email,
        String phone,
        String resumeLink,
        String coverLetter,
        ApplicationStatus status,
        LocalDate applicationDate,
        LocalDateTime interviewScheduledAt,
        String interviewMode,
        String interviewLetter,
        String offerLetter,
        String rejectionLetter
) {
}
