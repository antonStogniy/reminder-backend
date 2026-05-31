package com.example.reminder.notification;

import com.example.reminder.domain.Reminder;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final List<ReminderNotificationChannel> channels;

    public NotificationService(List<ReminderNotificationChannel> channels) {
        this.channels = channels;
    }

    public void send(Reminder reminder) {
        for (ReminderNotificationChannel channel : channels) {
            try {
                channel.send(reminder);
            } catch (Exception exception) {
                log.warn("Notification channel {} failed for reminder {}",
                        channel.getClass().getSimpleName(), reminder.getId(), exception);
            }
        }
    }
}
