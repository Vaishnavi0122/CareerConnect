package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.AuthProvider;
import com.jobportal.jobportal.model.UserRole;

public record AuthResponse(
        Long id,
        String fullName,
        String email,
        UserRole role,
        String companyName,
        AuthProvider provider,
        String apiToken,
        String message
) {
}
