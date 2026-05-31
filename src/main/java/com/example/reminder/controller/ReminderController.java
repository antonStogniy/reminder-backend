package com.example.reminder.controller;

import com.example.reminder.dto.CreateReminderRequest;
import com.example.reminder.dto.PageResponse;
import com.example.reminder.dto.ReminderResponse;
import com.example.reminder.dto.UpdateReminderRequest;
import com.example.reminder.service.ReminderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1")
public class ReminderController {
    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @PostMapping("/reminder/create")
    public ResponseEntity<ReminderResponse> create(@Valid @RequestBody CreateReminderRequest request) {
        ReminderResponse response = reminderService.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/reminder/" + response.id()))
                .body(response);
    }

    @GetMapping("/reminder/{id}")
    public ReminderResponse get(@PathVariable Long id) {
        return reminderService.get(id);
    }

    @PutMapping({"/reminder/{id}", "/reminder/edit/{id}"})
    public ReminderResponse update(@PathVariable Long id, @Valid @RequestBody UpdateReminderRequest request) {
        return reminderService.update(id, request);
    }

    @DeleteMapping({"/reminder/delete/{id}", "/reminder/delete"})
    public ResponseEntity<Void> delete(
            @PathVariable(required = false) Long id,
            @RequestParam(name = "id", required = false) Long queryId
    ) {
        Long reminderId = id != null ? id : queryId;
        if (reminderId == null) {
            throw new IllegalArgumentException("Reminder id is required");
        }
        reminderService.delete(reminderId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/list")
    public PageResponse<ReminderResponse> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime time,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") @Min(0) int current,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int total
    ) {
        return reminderService.list(search, date, time, sortBy, direction, current, total);
    }

    @GetMapping("/sort")
    public PageResponse<ReminderResponse> sort(
            @RequestParam(name = "by", defaultValue = "date") String by,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") @Min(0) int current,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int total) {
        return reminderService.list(null, null, null, by, direction, current, total);
    }

    @GetMapping({"/filtr", "/filter"})
    public PageResponse<ReminderResponse> filter(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime time,
            @RequestParam(defaultValue = "0") @Min(0) int current,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int total) {
        return reminderService.list(null, date, time, "date", "asc", current, total);
    }

    @GetMapping("/reminder/search")
    public PageResponse<ReminderResponse> search(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime time,
            @RequestParam(defaultValue = "0") @Min(0) int current,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int total) {
        return reminderService.list(query, date, time, "date", "asc", current, total);
    }
}
