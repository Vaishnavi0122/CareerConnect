package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.JobType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record JobResponse(
        Long id,
        String title,
        String company,
        String location,
        JobType jobType,
        String description,
        BigDecimal salary,
        String experienceLevel,
        LocalDate postedDate,
        boolean active
) {
}
