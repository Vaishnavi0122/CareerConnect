package com.jobportal.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ApplicationRequest(
        @NotNull Long jobId,
        @NotBlank String phone,
        @NotBlank String resumeLink,
        String coverLetter
) {
}
