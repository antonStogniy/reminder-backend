package com.example.reminder.service;

import com.example.reminder.domain.AppUser;
import com.example.reminder.domain.Reminder;
import com.example.reminder.dto.CreateReminderRequest;
import com.example.reminder.dto.PageResponse;
import com.example.reminder.dto.ReminderResponse;
import com.example.reminder.dto.UpdateReminderRequest;
import com.example.reminder.exception.NotFoundException;
import com.example.reminder.repository.ReminderQueryRepository;
import com.example.reminder.repository.ReminderRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReminderService {
    private final CurrentUserService currentUserService;
    private final ReminderRepository reminderRepository;
    private final ReminderQueryRepository reminderQueryRepository;
    private final ReminderSchedulerService schedulerService;

    public ReminderService(
            CurrentUserService currentUserService,
            ReminderRepository reminderRepository,
            ReminderQueryRepository reminderQueryRepository,
            ReminderSchedulerService schedulerService
    ) {
        this.currentUserService = currentUserService;
        this.reminderRepository = reminderRepository;
        this.reminderQueryRepository = reminderQueryRepository;
        this.schedulerService = schedulerService;
    }

    @Transactional
    public ReminderResponse create(CreateReminderRequest request) {
        AppUser user = currentUserService.getOrCreateCurrentUser();
        Reminder reminder = new Reminder(request.title(), request.description(), request.remind(), user);
        Reminder saved = reminderRepository.save(reminder);
        schedulerService.schedule(saved);
        return ReminderResponse.from(saved);
    }

    @Transactional
    public ReminderResponse get(Long id) {
        AppUser user = currentUserService.getOrCreateCurrentUser();
        Reminder reminder = reminderRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new NotFoundException("Reminder not found"));
        return ReminderResponse.from(reminder);
    }

    @Transactional
    public ReminderResponse update(Long id, UpdateReminderRequest request) {
        AppUser user = currentUserService.getOrCreateCurrentUser();
        Reminder reminder = reminderRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new NotFoundException("Reminder not found"));
        reminder.setTitle(request.title());
        reminder.setDescription(request.description());
        reminder.setRemind(request.remind());
        Reminder saved = reminderRepository.save(reminder);
        schedulerService.schedule(saved);
        return ReminderResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        AppUser user = currentUserService.getOrCreateCurrentUser();
        Reminder reminder = reminderRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new NotFoundException("Reminder not found"));
        reminderRepository.delete(reminder);
        schedulerService.unschedule(id);
    }

    @Transactional
    public PageResponse<ReminderResponse> list(
            String search,
            LocalDate date,
            LocalTime time,
            String sortBy,
            String direction,
            int current,
            int total) {
        AppUser user = currentUserService.getOrCreateCurrentUser();
        Page<Reminder> page = reminderQueryRepository.search(user.getId(),
                                                            search,
                                                            date,
                                                            time,
                                                            sortBy,
                                                            direction,
                                                            current,
                                                            total);
        return new PageResponse<>(
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getContent().stream().map(ReminderResponse::from).toList());
    }
}
