package com.example.reminder.repository;

import com.example.reminder.domain.Reminder;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    Optional<Reminder> findByIdAndUserId(Long id, Long userId);

    @Query("select r from Reminder r join fetch r.user where r.id = :id")
    Optional<Reminder> findByIdWithUser(@Param("id") Long id);

    List<Reminder> findAllByRemindAfter(LocalDateTime from);
}
