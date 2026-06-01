package com.notinano.repository;

import com.notinano.model.Routine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoutineRepository extends JpaRepository<Routine, Integer> {

    List<Routine> findByUserUserIdOrderByRoutineTimeAsc(Integer userId);

    List<Routine> findByUserUserIdAndDaysOfWeekContaining(Integer userId, String day);
}
