package com.notinano.controller;

import com.notinano.model.Routine;
import com.notinano.model.User;
import com.notinano.service.RoutineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/routines")
@RequiredArgsConstructor
public class RoutineController {

    private final RoutineService routineService;

    @GetMapping
    public ResponseEntity<List<Routine>> getRoutines(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String day) {
        if (day != null) {
            return ResponseEntity.ok(routineService.getUserRoutinesByDay(user.getUserId(), day.toUpperCase()));
        }
        return ResponseEntity.ok(routineService.getUserRoutines(user.getUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRoutine(@AuthenticationPrincipal User user, @PathVariable Integer id) {
        return routineService.getRoutineById(id)
                .filter(r -> r.getUser().getUserId().equals(user.getUserId()))
                .map(r -> ResponseEntity.ok((Object) r))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createRoutine(@AuthenticationPrincipal User user, @RequestBody Map<String, Object> request) {
        try {
            Routine routine = Routine.builder()
                    .user(user)
                    .routineName((String) request.get("routineName"))
                    .routineTime(LocalTime.parse((String) request.get("routineTime")))
                    .isFixedSchedule(request.get("isFixedSchedule") == null || (Boolean) request.get("isFixedSchedule"))
                    .daysOfWeek((String) request.get("daysOfWeek"))
                    .description((String) request.get("description"))
                    .build();

            if (request.get("flexibleEndTime") != null) {
                routine.setFlexibleEndTime(LocalTime.parse((String) request.get("flexibleEndTime")));
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(routineService.createRoutine(routine));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRoutine(@AuthenticationPrincipal User user,
                                            @PathVariable Integer id,
                                            @RequestBody Map<String, Object> request) {
        try {
            routineService.getRoutineById(id)
                    .filter(r -> r.getUser().getUserId().equals(user.getUserId()))
                    .orElseThrow(() -> new RuntimeException("Routine not found"));

            Routine updated = Routine.builder()
                    .routineName((String) request.get("routineName"))
                    .routineTime(LocalTime.parse((String) request.get("routineTime")))
                    .isFixedSchedule(request.get("isFixedSchedule") == null || (Boolean) request.get("isFixedSchedule"))
                    .daysOfWeek((String) request.get("daysOfWeek"))
                    .description((String) request.get("description"))
                    .build();

            if (request.get("flexibleEndTime") != null) {
                updated.setFlexibleEndTime(LocalTime.parse((String) request.get("flexibleEndTime")));
            }

            return ResponseEntity.ok(routineService.updateRoutine(id, updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRoutine(@AuthenticationPrincipal User user, @PathVariable Integer id) {
        routineService.getRoutineById(id)
                .filter(r -> r.getUser().getUserId().equals(user.getUserId()))
                .orElseThrow(() -> new RuntimeException("Routine not found or unauthorized"));

        routineService.deleteRoutine(id);
        return ResponseEntity.ok(Map.of("message", "Routine deleted"));
    }
}
