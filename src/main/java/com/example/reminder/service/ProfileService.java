package com.example.reminder.service;

import com.example.reminder.domain.AppUser;
import com.example.reminder.dto.ProfileRequest;
import com.example.reminder.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final CurrentUserService currentUserService;
    private final AppUserRepository userRepository;

    public ProfileService(CurrentUserService currentUserService, AppUserRepository userRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
    }

    @Transactional
    public AppUser currentProfile() {
        return currentUserService.getOrCreateCurrentUser();
    }

    @Transactional
    public AppUser update(ProfileRequest request) {
        AppUser user = currentUserService.getOrCreateCurrentUser();
        user.setEmail(request.email());
        user.setTelegramChatId(request.telegramChatId());
        return userRepository.save(user);
    }
}
