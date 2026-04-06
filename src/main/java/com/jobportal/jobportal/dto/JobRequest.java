package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record JobRequest(
        @NotBlank String title,
        @NotBlank String location,
        @NotNull JobType jobType,
        @NotBlank String description,
        @PositiveOrZero BigDecimal salary,
        @NotBlank String experienceLevel,
        boolean active
) {
}
