package com.example.reminder.service;

import com.example.reminder.domain.Reminder;
import com.example.reminder.job.ReminderNotificationJob;
import com.example.reminder.repository.ReminderRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReminderSchedulerService {
    private static final Logger log = LoggerFactory.getLogger(ReminderSchedulerService.class);
    private static final String GROUP = "reminders";
    public static final String REMINDER_ID = "reminderId";

    private final Scheduler scheduler;
    private final ReminderRepository reminderRepository;

    public ReminderSchedulerService(Scheduler scheduler, ReminderRepository reminderRepository) {
        this.scheduler = scheduler;
        this.reminderRepository = reminderRepository;
    }

    public void schedule(Reminder reminder) {
        if (reminder.getRemind().isBefore(LocalDateTime.now())) {
            unschedule(reminder.getId());
            return;
        }

        JobKey jobKey = jobKey(reminder.getId());
        TriggerKey triggerKey = triggerKey(reminder.getId());
        JobDataMap dataMap = new JobDataMap();
        dataMap.put(REMINDER_ID, reminder.getId());

        JobDetail job = JobBuilder.newJob(ReminderNotificationJob.class)
                .withIdentity(jobKey)
                .usingJobData(dataMap)
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(triggerKey)
                .forJob(job)
                .startAt(Date.from(reminder.getRemind().atZone(ZoneId.systemDefault()).toInstant()))
                .withSchedule(SimpleScheduleBuilder.simpleSchedule().withMisfireHandlingInstructionFireNow())
                .build();

        try {
            scheduler.deleteJob(jobKey);
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException exception) {
            throw new IllegalStateException("Cannot schedule reminder " + reminder.getId(), exception);
        }
    }

    public void unschedule(Long reminderId) {
        try {
            scheduler.deleteJob(jobKey(reminderId));
        } catch (SchedulerException exception) {
            log.warn("Cannot unschedule reminder {}", reminderId, exception);
        }
    }

    @Transactional(readOnly = true)
    public int rescheduleFutureReminders() {
        var futureReminders = reminderRepository.findAllByRemindAfter(LocalDateTime.now());
        futureReminders.forEach(this::schedule);
        return futureReminders.size();
    }

    private JobKey jobKey(Long reminderId) {
        return JobKey.jobKey("reminder-" + reminderId, GROUP);
    }

    private TriggerKey triggerKey(Long reminderId) {
        return TriggerKey.triggerKey("reminder-" + reminderId, GROUP);
    }
}
