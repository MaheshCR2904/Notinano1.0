package com.notinano.util;

import java.time.LocalDateTime;

/**
 * Utility class for date/time calculations related to reminders.
 */
public class DateUtil {

    /**
     * Calculate the scheduled datetime for a reminder based on event time
     * and minutes before the event.
     */
    public static LocalDateTime calculateReminderTime(LocalDateTime eventDatetime, int minutesBefore) {
        return eventDatetime.minusMinutes(minutesBefore);
    }

    /**
     * Check if a datetime is in the past.
     */
    public static boolean isPast(LocalDateTime dateTime) {
        return dateTime.isBefore(LocalDateTime.now());
    }

    /**
     * Check if a datetime is within the next N minutes.
     */
    public static boolean isWithinMinutes(LocalDateTime dateTime, int minutes) {
        LocalDateTime now = LocalDateTime.now();
        return !dateTime.isBefore(now) && dateTime.isBefore(now.plusMinutes(minutes));
    }
}
