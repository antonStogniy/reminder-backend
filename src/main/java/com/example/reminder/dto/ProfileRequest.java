package com.example.reminder.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @Email @Size(max = 320) String email,
        @Size(max = 128) String telegramChatId) {
}
