package com.example.springmodels.services;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.StreamSupport;
import java.util.stream.Collectors;
@Service
public class SessionTimeoutService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionRegistry sessionRegistry;

    private static final int SESSION_TIMEOUT_SECONDS = 60;

    @Scheduled(fixedRate = 30000)
    public void checkInactiveUsers() {
        try {
            List<ModelUser> users = userRepository.findAll();
            LocalDateTime now = LocalDateTime.now();

            for (ModelUser user : users) {
                if (user.getLastActivity() != null) {
                    long inactiveSeconds = java.time.Duration.between(user.getLastActivity(), now).getSeconds();

                    if (inactiveSeconds >= SESSION_TIMEOUT_SECONDS) {
                        expireUserSessions(user.getUsername());
                        System.out.println("User " + user.getUsername() + " logged out due to inactivity");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error checking inactive users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void expireUserSessions(String username) {
        try {
            sessionRegistry.getAllPrincipals().forEach(principal -> {
                if (principal instanceof org.springframework.security.core.userdetails.User) {
                    org.springframework.security.core.userdetails.User userDetails =
                            (org.springframework.security.core.userdetails.User) principal;

                    if (userDetails.getUsername().equals(username)) {
                        sessionRegistry.getAllSessions(principal, false).forEach(sessionInformation -> {
                            if (!sessionInformation.isExpired()) {
                                sessionInformation.expireNow();
                                SecurityContextHolder.clearContext();
                                System.out.println("Expired session for user: " + username);
                            }
                        });
                    }
                }
            });
        } catch (Exception e) {
            System.err.println("Error expiring sessions for user " + username + ": " + e.getMessage());
        }
    }
}