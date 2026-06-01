package com.notinano.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "routines")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Routine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "routine_id")
    private Integer routineId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Routine name is required")
    @Column(name = "routine_name", nullable = false)
    private String routineName;

    @NotNull(message = "Routine time is required")
    @Column(name = "routine_time", nullable = false)
    private LocalTime routineTime;

    @Column(name = "is_fixed_schedule")
    @Builder.Default
    private Boolean isFixedSchedule = true;

    @Column(name = "flexible_end_time")
    private LocalTime flexibleEndTime;

    @Column(name = "days_of_week", length = 50)
    private String daysOfWeek; // e.g., "MON,WED,FRI"

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
