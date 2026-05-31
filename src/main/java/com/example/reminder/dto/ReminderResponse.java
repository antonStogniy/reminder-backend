package com.example.reminder.dto;

import com.example.reminder.domain.Reminder;
import java.time.LocalDateTime;

public record ReminderResponse(
        Long id,
        String title,
        String description,
        LocalDateTime remind,
        Long userId) {
    public static ReminderResponse from(Reminder reminder) {
        return new ReminderResponse(
                reminder.getId(),
                reminder.getTitle(),
                reminder.getDescription(),
                reminder.getRemind(),
                reminder.getUser().getId()
        );
    }
}
