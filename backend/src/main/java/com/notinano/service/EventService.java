package com.notinano.service;

import com.notinano.model.Event;
import com.notinano.model.Reminder;
import com.notinano.model.User;
import com.notinano.repository.EventRepository;
import com.notinano.repository.ReminderRepository;
import com.notinano.util.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;
    private final ReminderRepository reminderRepository;

    @Transactional
    public Event createEvent(Event event) {
        Event savedEvent = eventRepository.save(event);
        createRemindersForEvent(savedEvent);
        log.info("Created event '{}' with ID {} and auto-generated reminders", event.getEventTitle(), savedEvent.getEventId());
        return savedEvent;
    }

    public List<Event> getUserEvents(Integer userId) {
        return eventRepository.findByUserUserIdOrderByEventDatetimeAsc(userId);
    }

    public List<Event> getUserEventsByType(Integer userId, Event.EventType eventType) {
        return eventRepository.findByUserUserIdAndEventType(userId, eventType);
    }

    public List<Event> getUpcomingEvents(Integer userId) {
        return eventRepository.findUpcomingByUserId(userId, LocalDateTime.now());
    }

    public List<Event> getEventsByDateRange(Integer userId, LocalDateTime start, LocalDateTime end) {
        return eventRepository.findByUserIdAndDateRange(userId, start, end);
    }

    public Optional<Event> getEventById(Integer eventId) {
        return eventRepository.findById(eventId);
    }

    @Transactional
    public Event updateEvent(Integer eventId, Event updatedEvent) {
        Event existing = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        existing.setEventTitle(updatedEvent.getEventTitle());
        existing.setEventDescription(updatedEvent.getEventDescription());
        existing.setEventType(updatedEvent.getEventType());
        existing.setEventDatetime(updatedEvent.getEventDatetime());
        existing.setIsRecurring(updatedEvent.getIsRecurring());
        existing.setRecurrenceType(updatedEvent.getRecurrenceType());
        existing.setRecurrenceEndDate(updatedEvent.getRecurrenceEndDate());

        Event saved = eventRepository.save(existing);

        // Recreate reminders for updated event time
        reminderRepository.deleteByEventEventId(eventId);
        createRemindersForEvent(saved);

        log.info("Updated event '{}' (ID {}), reminders regenerated", saved.getEventTitle(), eventId);
        return saved;
    }

    @Transactional
    public void deleteEvent(Integer eventId) {
        reminderRepository.deleteByEventEventId(eventId);
        eventRepository.deleteById(eventId);
        log.info("Deleted event ID {} and its reminders", eventId);
    }

    /**
     * Auto-create the cascading reminder chain for an event:
     * 1) 1 day before   → EMAIL
     * 2) 1 hour before  → EMAIL
     * 3) 15 min before  → EMAIL
     * 4) At event time  → WHATSAPP
     * 5) 1 min after    → CALL (fallback)
     */
    private void createRemindersForEvent(Event event) {
        LocalDateTime eventTime = event.getEventDatetime();

        // Only create reminders that are in the future
        createReminderIfFuture(event, 1440, Reminder.ReminderMethod.email, eventTime);   // 1 day before
        createReminderIfFuture(event, 60, Reminder.ReminderMethod.email, eventTime);     // 1 hour before
        createReminderIfFuture(event, 15, Reminder.ReminderMethod.email, eventTime);     // 15 min before
        createReminderIfFuture(event, 0, Reminder.ReminderMethod.whatsapp, eventTime);   // at event time
        createReminderIfFuture(event, -1, Reminder.ReminderMethod.call, eventTime);      // 1 min after (fallback call)
    }

    private void createReminderIfFuture(Event event, int minutesBefore,
                                         Reminder.ReminderMethod method, LocalDateTime eventTime) {
        LocalDateTime scheduledTime = DateUtil.calculateReminderTime(eventTime, minutesBefore);
        if (scheduledTime.isAfter(LocalDateTime.now())) {
            Reminder reminder = Reminder.builder()
                    .event(event)
                    .reminderTimeBefore(minutesBefore)
                    .reminderMethod(method)
                    .scheduledDatetime(scheduledTime)
                    .isSent(false)
                    .build();
            reminderRepository.save(reminder);
        }
    }
}
