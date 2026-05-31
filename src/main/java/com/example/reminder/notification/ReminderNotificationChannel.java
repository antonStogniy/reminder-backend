package com.example.reminder.notification;

import com.example.reminder.domain.Reminder;

public interface ReminderNotificationChannel {
    void send(Reminder reminder);
}
