package com.notinano.repository;

import com.notinano.model.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Integer> {

    List<NotificationLog> findByReminderReminderId(Integer reminderId);

    @Query("SELECT nl FROM NotificationLog nl JOIN nl.reminder r JOIN r.event e WHERE e.user.userId = :userId ORDER BY nl.sentAt DESC")
    List<NotificationLog> findByUserId(@Param("userId") Integer userId);
}
