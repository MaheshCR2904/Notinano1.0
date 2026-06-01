package com.notinano.service;

import com.notinano.model.*;
import com.notinano.repository.NotificationLogRepository;
import com.notinano.repository.ReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Orchestrator service that dispatches notifications to the correct channel
 * (Email, WhatsApp, or VoIP) based on the reminder method.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final EmailService emailService;
    private final WhatsAppService whatsAppService;
    private final VoIPService voIPService;
    private final ReminderRepository reminderRepository;
    private final NotificationLogRepository notificationLogRepository;

    /**
     * Process a single pending reminder: dispatch to the appropriate channel
     * and log the result.
     */
    @org.springframework.transaction.annotation.Transactional
    public void processReminder(Reminder reminder) {
        Event event = reminder.getEvent();
        User user = event.getUser();

        log.info("Processing reminder {} for event '{}' via {}",
                reminder.getReminderId(), event.getEventTitle(), reminder.getReminderMethod());

        boolean success = false;
        String responseStatus = null;

        switch (reminder.getReminderMethod()) {
            case email:
                String subject = "⏰ Reminder: " + event.getEventTitle();
                String body = buildEmailBody(event, reminder);
                success = emailService.sendEmail(user.getEmail(), subject, body);
                responseStatus = success ? "delivered" : "failed";
                break;

            case whatsapp:
                String whatsAppMsg = buildWhatsAppMessage(event);
                success = whatsAppService.sendWhatsAppMessage(
                        user.getWhatsappNumber() != null ? user.getWhatsappNumber() : user.getPhoneNumber(),
                        whatsAppMsg
                );
                responseStatus = success ? "delivered" : "failed";
                break;

            case call:
                String callResult = voIPService.makeCall(user.getPhoneNumber(), event.getEventTitle());
                success = "call_answered".equals(callResult);
                responseStatus = callResult;

                // If call missed, schedule a retry
                if ("call_missed".equals(callResult)) {
                    scheduleCallRetry(reminder);
                }
                break;
        }

        // Mark reminder as sent
        reminder.setIsSent(true);
        reminder.setSentAt(LocalDateTime.now());
        reminderRepository.save(reminder);

        // Log the notification
        logNotification(reminder, success, responseStatus, user);
    }

    /**
     * Get notification logs for a specific user.
     */
    public List<NotificationLog> getUserNotificationLogs(Integer userId) {
        return notificationLogRepository.findByUserId(userId);
    }

    /**
     * Get pending (upcoming) reminders for a user.
     */
    public List<Reminder> getPendingReminders(Integer userId) {
        return reminderRepository.findUpcomingByUserId(userId, LocalDateTime.now());
    }

    private String buildEmailBody(Event event, Reminder reminder) {
        String timeLabel;
        int minutesBefore = reminder.getReminderTimeBefore();
        if (minutesBefore >= 1440) {
            timeLabel = (minutesBefore / 1440) + " day(s)";
        } else if (minutesBefore >= 60) {
            timeLabel = (minutesBefore / 60) + " hour(s)";
        } else {
            timeLabel = minutesBefore + " minute(s)";
        }

        return String.format(
                "Hello!\n\n" +
                "This is a reminder that your event \"%s\" is coming up in %s.\n\n" +
                "📅 Event: %s\n" +
                "🕐 Time: %s\n" +
                "📝 Description: %s\n\n" +
                "— Notinano Reminder System",
                event.getEventTitle(),
                timeLabel,
                event.getEventTitle(),
                event.getEventDatetime().toString(),
                event.getEventDescription() != null ? event.getEventDescription() : "No description"
        );
    }

    private String buildWhatsAppMessage(Event event) {
        return String.format(
                "⏰ *NOTINANO REMINDER*\n\n" +
                "Your event *%s* is happening NOW!\n" +
                "🕐 %s\n" +
                "📝 %s",
                event.getEventTitle(),
                event.getEventDatetime().toString(),
                event.getEventDescription() != null ? event.getEventDescription() : ""
        );
    }

    private void scheduleCallRetry(Reminder originalReminder) {
        Reminder retry = Reminder.builder()
                .event(originalReminder.getEvent())
                .reminderTimeBefore(-1 * voIPService.getRetryDelayMinutes()) // negative = after event
                .reminderMethod(Reminder.ReminderMethod.call)
                .scheduledDatetime(LocalDateTime.now().plusMinutes(voIPService.getRetryDelayMinutes()))
                .isSent(false)
                .build();
        reminderRepository.save(retry);
        log.info("Scheduled call retry in {} minutes", voIPService.getRetryDelayMinutes());
    }

    private void logNotification(Reminder reminder, boolean success, String responseStatus, User user) {
        NotificationLog logEntry = NotificationLog.builder()
                .reminder(reminder)
                .notificationType(NotificationLog.NotificationType.valueOf(reminder.getReminderMethod().name()))
                .status(success ? NotificationLog.Status.sent : NotificationLog.Status.failed)
                .recipientAddress(getRecipientAddress(reminder, user))
                .responseStatus(responseStatus)
                .build();
        notificationLogRepository.save(logEntry);
    }

    private String getRecipientAddress(Reminder reminder, User user) {
        return switch (reminder.getReminderMethod()) {
            case email -> user.getEmail();
            case whatsapp -> user.getWhatsappNumber() != null ? user.getWhatsappNumber() : user.getPhoneNumber();
            case call -> user.getPhoneNumber();
        };
    }
}
