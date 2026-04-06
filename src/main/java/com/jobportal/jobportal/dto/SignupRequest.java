package com.jobportal.jobportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.jobportal.jobportal.model.UserRole;

public record SignupRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @Size(min = 6, message = "Password must be at least 6 characters") String password,
        @NotNull UserRole role,
        String companyName
) {
}
