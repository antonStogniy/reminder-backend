package com.example.reminder.job;

import com.example.reminder.notification.NotificationService;
import com.example.reminder.repository.ReminderRepository;
import com.example.reminder.service.ReminderSchedulerService;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

@DisallowConcurrentExecution
public class ReminderNotificationJob extends QuartzJobBean {
    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private NotificationService notificationService;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        Long reminderId = context.getMergedJobDataMap().getLong(ReminderSchedulerService.REMINDER_ID);
        reminderRepository.findByIdWithUser(reminderId).ifPresent(notificationService::send);
    }
}
