-- ============================================
-- NOTINANO DATABASE SCHEMA
-- MySQL 8.x Compatible
-- ============================================

CREATE DATABASE IF NOT EXISTS notinano_db;
USE notinano_db;

-- ============================================
-- USERS TABLE
-- ============================================
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    whatsapp_number VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================
-- EVENTS TABLE
-- ============================================
CREATE TABLE events (
    event_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    event_title VARCHAR(255) NOT NULL,
    event_description TEXT,
    event_type ENUM('daily_event', 'special_moment', 'place_visit', 'daily_note') NOT NULL,
    event_datetime DATETIME NOT NULL,
    is_recurring BOOLEAN DEFAULT FALSE,
    recurrence_type ENUM('daily', 'weekly', 'monthly', 'yearly') NULL,
    recurrence_end_date DATE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE INDEX idx_events_user_id ON events(user_id);
CREATE INDEX idx_events_datetime ON events(event_datetime);
CREATE INDEX idx_events_type ON events(event_type);

-- ============================================
-- ROUTINES / TIMETABLE TABLE
-- ============================================
CREATE TABLE routines (
    routine_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    routine_name VARCHAR(255) NOT NULL,
    routine_time TIME NOT NULL,
    is_fixed_schedule BOOLEAN DEFAULT TRUE,
    flexible_end_time TIME NULL,
    days_of_week VARCHAR(50), -- e.g., "MON,WED,FRI"
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE INDEX idx_routines_user_id ON routines(user_id);

-- ============================================
-- REMINDERS TABLE
-- ============================================
CREATE TABLE reminders (
    reminder_id INT PRIMARY KEY AUTO_INCREMENT,
    event_id INT NOT NULL,
    reminder_time_before INT NOT NULL, -- in minutes (15, 60, 1440)
    reminder_method ENUM('email', 'whatsapp', 'call') NOT NULL,
    is_sent BOOLEAN DEFAULT FALSE,
    scheduled_datetime DATETIME NOT NULL,
    sent_at DATETIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE
);

CREATE INDEX idx_reminders_scheduled ON reminders(scheduled_datetime, is_sent);
CREATE INDEX idx_reminders_event_id ON reminders(event_id);

-- ============================================
-- NOTIFICATION LOGS TABLE
-- ============================================
CREATE TABLE notification_logs (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    reminder_id INT NOT NULL,
    notification_type ENUM('email', 'whatsapp', 'call') NOT NULL,
    status ENUM('sent', 'failed', 'pending') NOT NULL,
    recipient_address VARCHAR(255),
    response_status VARCHAR(50), -- e.g., "call_answered", "call_missed"
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reminder_id) REFERENCES reminders(reminder_id) ON DELETE CASCADE
);

CREATE INDEX idx_notification_logs_reminder ON notification_logs(reminder_id);

-- ============================================
-- DAILY NOTES TABLE
-- ============================================
CREATE TABLE daily_notes (
    note_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    note_date DATE NOT NULL,
    note_content TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE INDEX idx_daily_notes_user_date ON daily_notes(user_id, note_date);
