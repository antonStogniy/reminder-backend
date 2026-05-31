package com.example.reminder.notification;

import com.example.reminder.domain.Reminder;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class EmailNotificationChannel implements ReminderNotificationChannel {
    private final JavaMailSender mailSender;

    public EmailNotificationChannel(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void send(Reminder reminder) {
        String email = reminder.getUser().getEmail();
        if (!StringUtils.hasText(email)) {
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Reminder: " + reminder.getTitle());
        message.setText(reminder.getDescription());
        mailSender.send(message);
    }
}
