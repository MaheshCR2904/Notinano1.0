package com.notinano.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reminders")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Reminder {

    public enum ReminderMethod {
        email, whatsapp, call
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reminder_id")
    private Integer reminderId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @NotNull
    @Column(name = "reminder_time_before", nullable = false)
    private Integer reminderTimeBefore; // in minutes

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "reminder_method", nullable = false)
    private ReminderMethod reminderMethod;

    @Column(name = "is_sent")
    @Builder.Default
    private Boolean isSent = false;

    @NotNull
    @Column(name = "scheduled_datetime", nullable = false)
    private LocalDateTime scheduledDatetime;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
