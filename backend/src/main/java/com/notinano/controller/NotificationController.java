package com.notinano.controller;

import com.notinano.model.NotificationLog;
import com.notinano.model.Reminder;
import com.notinano.model.User;
import com.notinano.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationLog>> getNotificationLogs(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(notificationService.getUserNotificationLogs(user.getUserId()));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Reminder>> getPendingReminders(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(notificationService.getPendingReminders(user.getUserId()));
    }
}
