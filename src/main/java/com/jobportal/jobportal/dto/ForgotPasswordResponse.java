package com.jobportal.jobportal.dto;

public record ForgotPasswordResponse(
        String message,
        String resetToken
) {
}
