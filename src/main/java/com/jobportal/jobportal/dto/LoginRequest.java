package com.jobportal.jobportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.jobportal.jobportal.model.UserRole;

public record LoginRequest(
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotNull UserRole role
) {
}
