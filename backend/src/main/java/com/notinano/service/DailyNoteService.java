package com.notinano.service;

import com.notinano.model.DailyNote;
import com.notinano.repository.DailyNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DailyNoteService {

    private final DailyNoteRepository dailyNoteRepository;

    public DailyNote createOrUpdate(DailyNote note) {
        // Check if note exists for this user+date, update if so
        Optional<DailyNote> existing = dailyNoteRepository
                .findByUserUserIdAndNoteDate(note.getUser().getUserId(), note.getNoteDate());

        if (existing.isPresent()) {
            DailyNote existingNote = existing.get();
            existingNote.setNoteContent(note.getNoteContent());
            return dailyNoteRepository.save(existingNote);
        }

        return dailyNoteRepository.save(note);
    }

    public List<DailyNote> getUserNotes(Integer userId) {
        return dailyNoteRepository.findByUserUserIdOrderByNoteDateDesc(userId);
    }

    public Optional<DailyNote> getNoteByDate(Integer userId, LocalDate date) {
        return dailyNoteRepository.findByUserUserIdAndNoteDate(userId, date);
    }

    public Optional<DailyNote> getNoteById(Integer noteId) {
        return dailyNoteRepository.findById(noteId);
    }

    public void deleteNote(Integer noteId) {
        dailyNoteRepository.deleteById(noteId);
    }
}
