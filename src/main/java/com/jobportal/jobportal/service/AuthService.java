package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.AuthResponse;
import com.jobportal.jobportal.dto.ForgotPasswordResponse;
import com.jobportal.jobportal.dto.GoogleAuthRequest;
import com.jobportal.jobportal.dto.LoginRequest;
import com.jobportal.jobportal.dto.ResetPasswordRequest;
import com.jobportal.jobportal.dto.SignupRequest;
import com.jobportal.jobportal.model.AuthProvider;
import com.jobportal.jobportal.model.UserAccount;
import com.jobportal.jobportal.model.UserRole;
import com.jobportal.jobportal.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionAuthService sessionAuthService;
    private final Random random = new Random();

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       SessionAuthService sessionAuthService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionAuthService = sessionAuthService;
    }

    public AuthResponse signup(SignupRequest request, HttpSession session) {
        userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .ifPresent(user -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
                });

        validateRoleSpecificFields(request.role(), request.companyName());

        UserAccount user = new UserAccount();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizeEmail(request.email()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setRole(request.role());
        user.setCompanyName(request.role() == UserRole.EMPLOYER ? request.companyName().trim() : null);
        user.setApiToken(generateApiToken());

        UserAccount savedUser = userRepository.save(user);
        sessionAuthService.signIn(session, savedUser);
        return toResponse(savedUser, "Signup successful");
    }

    public AuthResponse login(LoginRequest request, HttpSession session) {
        UserAccount user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (user.getRole() != request.role()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Use the correct login for your account type");
        }

        if (user.getAuthProvider() == AuthProvider.GOOGLE && (user.getPasswordHash() == null || user.getPasswordHash().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use Continue with Google for this account");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect password");
        }

        ensureApiToken(user);
        sessionAuthService.signIn(session, user);
        return toResponse(userRepository.save(user), "Login successful");
    }

    public AuthResponse continueWithGoogle(GoogleAuthRequest request, HttpSession session) {
        String email = normalizeEmail(request.email());
        validateRoleSpecificFields(request.role(), request.companyName());
        UserAccount user = userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> {
                    UserAccount newUser = new UserAccount();
                    newUser.setFullName(request.fullName().trim());
                    newUser.setEmail(email);
                    newUser.setAuthProvider(AuthProvider.GOOGLE);
                    newUser.setRole(request.role());
                    newUser.setCompanyName(request.role() == UserRole.EMPLOYER ? request.companyName().trim() : null);
                    return newUser;
                });

        if (user.getRole() != request.role()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Use the correct Google sign-in flow for your account type");
        }

        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setAuthProvider(AuthProvider.GOOGLE);
        ensureApiToken(user);
        if (request.role() == UserRole.EMPLOYER) {
            user.setCompanyName(request.companyName().trim());
        }
        UserAccount savedUser = userRepository.save(user);
        sessionAuthService.signIn(session, savedUser);
        return toResponse(savedUser, "Signed in with Google");
    }

    public ForgotPasswordResponse forgotPassword(String emailAddress) {
        UserAccount user = userRepository.findByEmailIgnoreCase(normalizeEmail(emailAddress))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (user.getAuthProvider() == AuthProvider.GOOGLE && (user.getPasswordHash() == null || user.getPasswordHash().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This account uses Google sign-in");
        }

        String resetToken = generateResetToken();
        user.setResetToken(resetToken);
        user.setResetTokenExpiresAt(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);

        return new ForgotPasswordResponse("Reset code generated. Use it to set a new password.", resetToken);
    }

    public AuthResponse currentUser(UserAccount user) {
        return toResponse(user, "Session active");
    }

    public AuthResponse resetPassword(ResetPasswordRequest request) {
        UserAccount user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (user.getResetToken() == null || !user.getResetToken().equals(request.resetToken())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid reset code");
        }

        if (user.getResetTokenExpiresAt() == null || user.getResetTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reset code has expired");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setResetToken(null);
        user.setResetTokenExpiresAt(null);
        ensureApiToken(user);

        return toResponse(userRepository.save(user), "Password reset successful");
    }

    private AuthResponse toResponse(UserAccount user, String message) {
        return new AuthResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCompanyName(),
                user.getAuthProvider(),
                user.getApiToken(),
                message
        );
    }

    private void validateRoleSpecificFields(UserRole role, String companyName) {
        if (role == UserRole.EMPLOYER && (companyName == null || companyName.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Company name is required for employer accounts");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void ensureApiToken(UserAccount user) {
        if (user.getApiToken() == null || user.getApiToken().isBlank()) {
            user.setApiToken(generateApiToken());
        }
    }

    private String generateApiToken() {
        return UUID.randomUUID().toString();
    }

    private String generateResetToken() {
        int value = 100000 + random.nextInt(900000);
        return String.valueOf(value);
    }
}
