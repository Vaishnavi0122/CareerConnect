package com.jobportal.jobportal.service;

import com.jobportal.jobportal.model.UserAccount;
import com.jobportal.jobportal.model.UserRole;
import com.jobportal.jobportal.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SessionAuthService {

    private static final String USER_ID_SESSION_KEY = "careerConnectUserId";

    private final UserRepository userRepository;

    public SessionAuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void signIn(HttpSession session, UserAccount user) {
        session.setAttribute(USER_ID_SESSION_KEY, user.getId());
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    public UserAccount requireAuthenticatedUser(HttpSession session) {
        return requireAuthenticatedUser(session, null);
    }

    public UserAccount requireAuthenticatedUser(HttpSession session, HttpServletRequest request) {
        UserAccount tokenUser = resolveTokenUser(request);
        if (tokenUser != null) {
            return tokenUser;
        }

        Object rawUserId = session.getAttribute(USER_ID_SESSION_KEY);
        if (!(rawUserId instanceof Long userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first or provide a valid API token");
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is no longer valid"));
    }

    public UserAccount requireRole(HttpSession session, UserRole role) {
        return requireRole(session, null, role);
    }

    public UserAccount requireRole(HttpSession session, HttpServletRequest request, UserRole role) {
        UserAccount user = requireAuthenticatedUser(session, request);
        if (user.getRole() != role) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this action");
        }
        return user;
    }

    private UserAccount resolveTokenUser(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String header = request.getHeader("Authorization");
        String token = null;
        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7).trim();
        }

        if ((token == null || token.isBlank())) {
            token = request.getHeader("X-API-TOKEN");
        }

        if (token == null || token.isBlank()) {
            return null;
        }

        return userRepository.findByApiToken(token.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid API token"));
    }
}
