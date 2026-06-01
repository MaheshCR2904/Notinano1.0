package com.notinano.repository;

import com.notinano.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Integer> {

    List<Event> findByUserUserIdOrderByEventDatetimeAsc(Integer userId);

    List<Event> findByUserUserIdAndEventType(Integer userId, Event.EventType eventType);

    @Query("SELECT e FROM Event e WHERE e.user.userId = :userId AND e.eventDatetime BETWEEN :start AND :end ORDER BY e.eventDatetime ASC")
    List<Event> findByUserIdAndDateRange(
            @Param("userId") Integer userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT e FROM Event e WHERE e.user.userId = :userId AND e.eventDatetime >= :now ORDER BY e.eventDatetime ASC")
    List<Event> findUpcomingByUserId(@Param("userId") Integer userId, @Param("now") LocalDateTime now);
}
