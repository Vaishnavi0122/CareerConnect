package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ApplicationStatusUpdateRequest(
        @NotNull ApplicationStatus status,
        LocalDateTime interviewScheduledAt,
        String interviewMode,
        String interviewLetter,
        String offerLetter,
        String rejectionLetter
) {
}
