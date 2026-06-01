package com.notinano.service;

import com.notinano.model.Routine;
import com.notinano.repository.RoutineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoutineService {

    private final RoutineRepository routineRepository;

    public Routine createRoutine(Routine routine) {
        return routineRepository.save(routine);
    }

    public List<Routine> getUserRoutines(Integer userId) {
        return routineRepository.findByUserUserIdOrderByRoutineTimeAsc(userId);
    }

    public List<Routine> getUserRoutinesByDay(Integer userId, String day) {
        return routineRepository.findByUserUserIdAndDaysOfWeekContaining(userId, day);
    }

    public Optional<Routine> getRoutineById(Integer routineId) {
        return routineRepository.findById(routineId);
    }

    public Routine updateRoutine(Integer routineId, Routine updated) {
        Routine existing = routineRepository.findById(routineId)
                .orElseThrow(() -> new RuntimeException("Routine not found"));

        existing.setRoutineName(updated.getRoutineName());
        existing.setRoutineTime(updated.getRoutineTime());
        existing.setIsFixedSchedule(updated.getIsFixedSchedule());
        existing.setFlexibleEndTime(updated.getFlexibleEndTime());
        existing.setDaysOfWeek(updated.getDaysOfWeek());
        existing.setDescription(updated.getDescription());

        return routineRepository.save(existing);
    }

    public void deleteRoutine(Integer routineId) {
        routineRepository.deleteById(routineId);
    }
}
