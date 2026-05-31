package com.example.reminder.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CreateReminderRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 4096) String description,
        @NotNull @Future LocalDateTime remind) {
}
