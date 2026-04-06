package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.AuthResponse;
import com.jobportal.jobportal.dto.ForgotPasswordRequest;
import com.jobportal.jobportal.dto.ForgotPasswordResponse;
import com.jobportal.jobportal.dto.GoogleAuthRequest;
import com.jobportal.jobportal.dto.LoginRequest;
import com.jobportal.jobportal.dto.ResetPasswordRequest;
import com.jobportal.jobportal.dto.SignupRequest;
import com.jobportal.jobportal.service.AuthService;
import com.jobportal.jobportal.service.SessionAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionAuthService sessionAuthService;

    public AuthController(AuthService authService, SessionAuthService sessionAuthService) {
        this.authService = authService;
        this.sessionAuthService = sessionAuthService;
    }

    @PostMapping("/signup")
    public AuthResponse signup(@Valid @RequestBody SignupRequest request, HttpSession session) {
        return authService.signup(request, session);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        return authService.login(request, session);
    }

    @PostMapping("/google")
    public AuthResponse continueWithGoogle(@Valid @RequestBody GoogleAuthRequest request, HttpSession session) {
        return authService.continueWithGoogle(request, session);
    }

    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request.email());
    }

    @PostMapping("/reset-password")
    public AuthResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }

    @GetMapping("/me")
    public AuthResponse currentUser(HttpSession session, HttpServletRequest request) {
        return authService.currentUser(sessionAuthService.requireAuthenticatedUser(session, request));
    }

    @PostMapping("/me")
    public AuthResponse currentUserPost(HttpSession session, HttpServletRequest request) {
        return authService.currentUser(sessionAuthService.requireAuthenticatedUser(session, request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        sessionAuthService.logout(session);
        return ResponseEntity.noContent().build();
    }
}
