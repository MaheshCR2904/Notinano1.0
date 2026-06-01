package com.notinano.repository;

import com.notinano.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Integer> {

    @Query("SELECT r FROM Reminder r JOIN FETCH r.event e JOIN FETCH e.user WHERE r.isSent = false AND r.scheduledDatetime <= :now")
    List<Reminder> findPendingReminders(@Param("now") LocalDateTime now);

    List<Reminder> findByEventEventId(Integer eventId);

    @Query("SELECT r FROM Reminder r JOIN r.event e WHERE e.user.userId = :userId AND r.isSent = false AND r.scheduledDatetime >= :now ORDER BY r.scheduledDatetime ASC")
    List<Reminder> findUpcomingByUserId(@Param("userId") Integer userId, @Param("now") LocalDateTime now);

    void deleteByEventEventId(Integer eventId);
}
