package com.notinano.controller;

import com.notinano.model.Event;
import com.notinano.model.User;
import com.notinano.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<List<Event>> getEvents(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String date) {

        if (type != null) {
            Event.EventType eventType = Event.EventType.valueOf(type);
            return ResponseEntity.ok(eventService.getUserEventsByType(user.getUserId(), eventType));
        }
        if (date != null) {
            LocalDate d = LocalDate.parse(date);
            return ResponseEntity.ok(eventService.getEventsByDateRange(
                    user.getUserId(),
                    d.atStartOfDay(),
                    d.atTime(LocalTime.MAX)
            ));
        }
        return ResponseEntity.ok(eventService.getUserEvents(user.getUserId()));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<Event>> getUpcomingEvents(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(eventService.getUpcomingEvents(user.getUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEvent(@AuthenticationPrincipal User user, @PathVariable Integer id) {
        return eventService.getEventById(id)
                .filter(e -> e.getUser().getUserId().equals(user.getUserId()))
                .map(e -> ResponseEntity.ok((Object) e))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createEvent(@AuthenticationPrincipal User user, @RequestBody Map<String, Object> request) {
        try {
            Event event = Event.builder()
                    .user(user)
                    .eventTitle((String) request.get("eventTitle"))
                    .eventDescription((String) request.get("eventDescription"))
                    .eventType(Event.EventType.valueOf((String) request.get("eventType")))
                    .eventDatetime(LocalDateTime.parse((String) request.get("eventDatetime")))
                    .isRecurring(request.get("isRecurring") != null && (Boolean) request.get("isRecurring"))
                    .build();

            if (event.getIsRecurring() && request.get("recurrenceType") != null) {
                event.setRecurrenceType(Event.RecurrenceType.valueOf((String) request.get("recurrenceType")));
                if (request.get("recurrenceEndDate") != null) {
                    event.setRecurrenceEndDate(LocalDate.parse((String) request.get("recurrenceEndDate")));
                }
            }

            Event created = eventService.createEvent(event);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEvent(@AuthenticationPrincipal User user,
                                          @PathVariable Integer id,
                                          @RequestBody Map<String, Object> request) {
        try {
            // Verify ownership
            Event existing = eventService.getEventById(id)
                    .filter(e -> e.getUser().getUserId().equals(user.getUserId()))
                    .orElseThrow(() -> new RuntimeException("Event not found"));

            Event updated = Event.builder()
                    .eventTitle((String) request.get("eventTitle"))
                    .eventDescription((String) request.get("eventDescription"))
                    .eventType(Event.EventType.valueOf((String) request.get("eventType")))
                    .eventDatetime(LocalDateTime.parse((String) request.get("eventDatetime")))
                    .isRecurring(request.get("isRecurring") != null && (Boolean) request.get("isRecurring"))
                    .build();

            if (updated.getIsRecurring() && request.get("recurrenceType") != null) {
                updated.setRecurrenceType(Event.RecurrenceType.valueOf((String) request.get("recurrenceType")));
                if (request.get("recurrenceEndDate") != null) {
                    updated.setRecurrenceEndDate(LocalDate.parse((String) request.get("recurrenceEndDate")));
                }
            }

            return ResponseEntity.ok(eventService.updateEvent(id, updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEvent(@AuthenticationPrincipal User user, @PathVariable Integer id) {
        eventService.getEventById(id)
                .filter(e -> e.getUser().getUserId().equals(user.getUserId()))
                .orElseThrow(() -> new RuntimeException("Event not found or unauthorized"));

        eventService.deleteEvent(id);
        return ResponseEntity.ok(Map.of("message", "Event deleted"));
    }
}
