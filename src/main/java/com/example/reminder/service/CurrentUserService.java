package com.example.reminder.service;

import com.example.reminder.domain.AppUser;
import com.example.reminder.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CurrentUserService {
    private final AppUserRepository userRepository;

    public CurrentUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AppUser getOrCreateCurrentUser() {
        String subject = currentSubject();
        return userRepository.findByOauth2Subject(subject)
                .orElseGet(() -> userRepository.save(new AppUser(subject)));
    }

    public String currentSubject() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException("Authenticated user was not found");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof Jwt jwt && StringUtils.hasText(jwt.getSubject())) {
            return jwt.getSubject();
        }

        if (StringUtils.hasText(authentication.getName())) {
            return authentication.getName();
        }

        throw new IllegalArgumentException("OAuth2 subject was not found in token");
    }
}
