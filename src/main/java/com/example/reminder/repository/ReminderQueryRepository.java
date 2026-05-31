package com.example.reminder.repository;

import com.example.reminder.domain.Reminder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
public class ReminderQueryRepository {
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "name", "r.title",
            "title", "r.title",
            "date", "r.remind",
            "time", "r.remind"
    );

    @PersistenceContext
    private EntityManager entityManager;

    public Page<Reminder> search(
            Long userId,
            String search,
            LocalDate date,
            LocalTime time,
            String sortBy,
            String direction,
            int current,
            int total
    ) {
        StringBuilder where = new StringBuilder(" WHERE r.user.id = :userId ");
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);

        addSearchCondition(where, params, search);
        addDateCondition(where, params, date);
        addTimeCondition(where, params, time);

        String orderColumn = SORT_COLUMNS.getOrDefault(normalize(sortBy), "r.remind");
        String orderDirection = "desc".equalsIgnoreCase(direction) ? "DESC" : "ASC";
        int page = Math.max(current, 0);
        int size = total <= 0 ? 20 : Math.min(total, 100);
        Pageable pageable = PageRequest.of(page, size);

        TypedQuery<Long> countQuery = entityManager.createQuery(
                "SELECT COUNT(r) FROM Reminder r" + where,
                Long.class
        );
        TypedQuery<Reminder> dataQuery = entityManager.createQuery(
                "SELECT r FROM Reminder r JOIN FETCH r.user" + where + " ORDER BY " + orderColumn + " " + orderDirection,
                Reminder.class
        );

        params.forEach((key, value) -> {
            countQuery.setParameter(key, value);
            dataQuery.setParameter(key, value);
        });

        dataQuery.setFirstResult((int) pageable.getOffset());
        dataQuery.setMaxResults(pageable.getPageSize());

        List<Reminder> content = dataQuery.getResultList();
        Long count = countQuery.getSingleResult();
        return new PageImpl<>(content, pageable, count);
    }

    private void addSearchCondition(StringBuilder where, Map<String, Object> params, String search) {
        if (!StringUtils.hasText(search)) {
            return;
        }

        String normalized = search.trim().toLowerCase(Locale.ROOT);
        StringBuilder condition = new StringBuilder(" AND (lower(r.title) LIKE :search OR lower(r.description) LIKE :search ");
        params.put("search", "%" + normalized + "%");

        LocalDate parsedDate = parseDate(normalized);
        if (parsedDate != null) {
            condition.append(" OR (r.remind >= :searchDateFrom AND r.remind < :searchDateTo) ");
            params.put("searchDateFrom", parsedDate.atStartOfDay());
            params.put("searchDateTo", parsedDate.plusDays(1).atStartOfDay());
        }

        LocalTime parsedTime = parseTime(normalized);
        if (parsedTime != null) {
            condition.append(" OR (hour(r.remind) = :searchHour AND minute(r.remind) = :searchMinute) ");
            params.put("searchHour", parsedTime.getHour());
            params.put("searchMinute", parsedTime.getMinute());
        }

        condition.append(") ");
        where.append(condition);
    }

    private void addDateCondition(StringBuilder where, Map<String, Object> params, LocalDate date) {
        if (date == null) {
            return;
        }

        LocalDateTime dateFrom = date.atStartOfDay();
        LocalDateTime dateTo = date.plusDays(1).atStartOfDay();
        where.append(" AND r.remind >= :dateFrom AND r.remind < :dateTo ");
        params.put("dateFrom", dateFrom);
        params.put("dateTo", dateTo);
    }

    private void addTimeCondition(StringBuilder where, Map<String, Object> params, LocalTime time) {
        if (time == null) {
            return;
        }

        where.append(" AND hour(r.remind) = :timeHour AND minute(r.remind) = :timeMinute ");
        params.put("timeHour", time.getHour());
        params.put("timeMinute", time.getMinute());
    }

    private LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private LocalTime parseTime(String value) {
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
