package com.notinano.controller;

import com.notinano.model.DailyNote;
import com.notinano.model.User;
import com.notinano.service.DailyNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class DailyNoteController {

    private final DailyNoteService dailyNoteService;

    @GetMapping
    public ResponseEntity<List<DailyNote>> getNotes(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dailyNoteService.getUserNotes(user.getUserId()));
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<?> getNoteByDate(@AuthenticationPrincipal User user, @PathVariable String date) {
        return dailyNoteService.getNoteByDate(user.getUserId(), LocalDate.parse(date))
                .map(n -> ResponseEntity.ok((Object) n))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createNote(@AuthenticationPrincipal User user, @RequestBody Map<String, String> request) {
        try {
            DailyNote note = DailyNote.builder()
                    .user(user)
                    .noteDate(LocalDate.parse(request.get("noteDate")))
                    .noteContent(request.get("noteContent"))
                    .build();

            return ResponseEntity.status(HttpStatus.CREATED).body(dailyNoteService.createOrUpdate(note));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@AuthenticationPrincipal User user,
                                         @PathVariable Integer id,
                                         @RequestBody Map<String, String> request) {
        try {
            DailyNote existing = dailyNoteService.getNoteById(id)
                    .filter(n -> n.getUser().getUserId().equals(user.getUserId()))
                    .orElseThrow(() -> new RuntimeException("Note not found"));

            existing.setNoteContent(request.get("noteContent"));
            if (request.get("noteDate") != null) {
                existing.setNoteDate(LocalDate.parse(request.get("noteDate")));
            }

            return ResponseEntity.ok(dailyNoteService.createOrUpdate(existing));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(@AuthenticationPrincipal User user, @PathVariable Integer id) {
        dailyNoteService.getNoteById(id)
                .filter(n -> n.getUser().getUserId().equals(user.getUserId()))
                .orElseThrow(() -> new RuntimeException("Note not found or unauthorized"));

        dailyNoteService.deleteNote(id);
        return ResponseEntity.ok(Map.of("message", "Note deleted"));
    }
}
