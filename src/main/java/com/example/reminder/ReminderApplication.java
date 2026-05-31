package com.example.reminder;

import com.example.reminder.service.ReminderSchedulerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ReminderApplication {
    private static final Logger log = LoggerFactory.getLogger(ReminderApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ReminderApplication.class, args);
    }

    @Bean
    CommandLineRunner rescheduleActualReminders(ReminderSchedulerService schedulerService) {
        return args -> {
            int count = schedulerService.rescheduleFutureReminders();
            log.info("Rescheduled {} future reminders", count);
        };
    }
}
