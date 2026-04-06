package com.jobportal.jobportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.jobportal.jobportal.model.UserRole;

public record GoogleAuthRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @NotNull UserRole role,
        String companyName
) {
}
