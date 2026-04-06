package com.jobportal.jobportal.service;

import com.jobportal.jobportal.model.UserAccount;
import com.jobportal.jobportal.model.UserRole;
import com.jobportal.jobportal.repository.UserRepository;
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
        Object rawUserId = session.getAttribute(USER_ID_SESSION_KEY);
        if (!(rawUserId instanceof Long userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first");
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is no longer valid"));
    }

    public UserAccount requireRole(HttpSession session, UserRole role) {
        UserAccount user = requireAuthenticatedUser(session);
        if (user.getRole() != role) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this action");
        }
        return user;
    }
}
