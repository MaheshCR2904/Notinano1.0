package com.notinano.scheduler;

import com.notinano.model.Reminder;
import com.notinano.repository.ReminderRepository;
import com.notinano.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduled task that runs every 60 seconds to check for pending reminders
 * and dispatch notifications via the NotificationService.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduler {

    private final ReminderRepository reminderRepository;
    private final NotificationService notificationService;

    @Scheduled(fixedRateString = "${app.scheduler.check-interval-ms}")
    public void checkAndSendReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> pendingReminders = reminderRepository.findPendingReminders(now);

        if (!pendingReminders.isEmpty()) {
            log.info("🔔 Found {} pending reminder(s) to process", pendingReminders.size());
        }

        for (Reminder reminder : pendingReminders) {
            try {
                notificationService.processReminder(reminder);
            } catch (Exception e) {
                log.error("Error processing reminder {}: {}", reminder.getReminderId(), e.getMessage(), e);
            }
        }
    }
}
