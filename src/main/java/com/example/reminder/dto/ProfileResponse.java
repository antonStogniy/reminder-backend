package com.example.reminder.dto;

import com.example.reminder.domain.AppUser;

public record ProfileResponse(
        Long id,
        String oauth2Subject,
        String email,
        String telegramChatId) {
    public static ProfileResponse from(AppUser user) {
        return new ProfileResponse(user.getId(), user.getOauth2Subject(), user.getEmail(), user.getTelegramChatId());
    }
}
