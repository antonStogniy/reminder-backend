package com.example.reminder.dto;

import java.util.List;

public record PageResponse<T>(long total, int current, int pageSize, int totalPages, List<T> items) {
}
