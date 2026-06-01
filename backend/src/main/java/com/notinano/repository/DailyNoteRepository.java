package com.notinano.repository;

import com.notinano.model.DailyNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyNoteRepository extends JpaRepository<DailyNote, Integer> {

    List<DailyNote> findByUserUserIdOrderByNoteDateDesc(Integer userId);

    Optional<DailyNote> findByUserUserIdAndNoteDate(Integer userId, LocalDate noteDate);

    List<DailyNote> findByUserUserIdAndNoteDateBetween(Integer userId, LocalDate start, LocalDate end);
}
