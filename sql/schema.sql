-- Online Event Management System - MySQL 8.0 Schema
-- Run this script first: mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS online_event_manager
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE online_event_manager;

-- Drop in reverse dependency order for clean re-initialization
DROP TABLE IF EXISTS waitlist_entries;
DROP TABLE IF EXISTS system_activities;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS payment_demo_records;
DROP TABLE IF EXISTS ticket_purchases;
DROP TABLE IF EXISTS registrations;
DROP TABLE IF EXISTS ticket_types;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS system_settings;
DROP TABLE IF EXISTS users;

-- 1. Users and Roles
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'ORGANIZER', 'ATTENDEE') NOT NULL DEFAULT 'ATTENDEE',
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    city VARCHAR(100) NULL,
    age_band ENUM('NOT_PROVIDED', 'UNDER_18', 'AGE_18_24', 'AGE_25_34', 'AGE_35_44', 'AGE_45_54', 'AGE_55_PLUS')
        NOT NULL DEFAULT 'NOT_PROVIDED',
    notifications_opt_in BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    INDEX idx_users_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Events and Admin Approval Decisions
CREATE TABLE events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    organizer_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    event_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NULL,
    registration_deadline DATETIME NOT NULL,
    venue VARCHAR(200) NOT NULL,
    city VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    status ENUM('DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'REJECTED', 'CANCELLED') NOT NULL DEFAULT 'DRAFT',
    reviewed_by BIGINT NULL,
    review_decision_note VARCHAR(500) NULL,
    reviewed_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_events_organizer FOREIGN KEY (organizer_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_events_reviewer FOREIGN KEY (reviewed_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_events_capacity CHECK (capacity > 0),
    INDEX idx_events_status_date (status, event_date),
    INDEX idx_events_organizer (organizer_id),
    INDEX idx_events_category (category),
    INDEX idx_events_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Ticket Types and Inventory
CREATE TABLE ticket_types (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    description VARCHAR(255) NULL,
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_quantity INT NOT NULL,
    available_quantity INT NOT NULL,
    max_per_order INT NOT NULL DEFAULT 5,
    sales_end_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ticket_types_event_name (event_id, name),
    CONSTRAINT fk_ticket_types_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT chk_ticket_price CHECK (price >= 0.00),
    CONSTRAINT chk_ticket_total_qty CHECK (total_quantity >= 1),
    CONSTRAINT chk_ticket_avail_qty CHECK (available_quantity >= 0 AND available_quantity <= total_quantity),
    CONSTRAINT chk_ticket_max_order CHECK (max_per_order >= 1),
    INDEX idx_ticket_types_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Event Registrations
CREATE TABLE registrations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    attendee_id BIGINT NOT NULL,
    registration_code VARCHAR(32) NOT NULL,
    status ENUM('CONFIRMED', 'CANCELLED', 'WAITLISTED') NOT NULL DEFAULT 'CONFIRMED',
    notes VARCHAR(300) NULL,
    registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at DATETIME NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_registrations_code (registration_code),
    UNIQUE KEY uk_registrations_event_attendee (event_id, attendee_id),
    CONSTRAINT fk_registrations_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT fk_registrations_attendee FOREIGN KEY (attendee_id) REFERENCES users (id) ON DELETE RESTRICT,
    INDEX idx_registrations_attendee_status (attendee_id, status),
    INDEX idx_registrations_event_status (event_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Ticket Purchases
CREATE TABLE ticket_purchases (
    id BIGINT NOT NULL AUTO_INCREMENT,
    registration_id BIGINT NOT NULL,
    event_id BIGINT NOT NULL,
    attendee_id BIGINT NOT NULL,
    ticket_type_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    ticket_code VARCHAR(40) NOT NULL,
    status ENUM('ACTIVE', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE',
    purchased_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at DATETIME NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ticket_purchases_code (ticket_code),
    CONSTRAINT fk_purchases_registration FOREIGN KEY (registration_id) REFERENCES registrations (id) ON DELETE RESTRICT,
    CONSTRAINT fk_purchases_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT fk_purchases_attendee FOREIGN KEY (attendee_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_purchases_ticket_type FOREIGN KEY (ticket_type_id) REFERENCES ticket_types (id) ON DELETE RESTRICT,
    CONSTRAINT chk_purchases_qty CHECK (quantity >= 1),
    CONSTRAINT chk_purchases_amounts CHECK (unit_price >= 0.00 AND total_amount >= 0.00),
    INDEX idx_purchases_attendee (attendee_id, status),
    INDEX idx_purchases_event (event_id, status),
    INDEX idx_purchases_ticket_type (ticket_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Demo Payment Records (Strictly no real card data stored)
CREATE TABLE payment_demo_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    purchase_id BIGINT NOT NULL,
    demo_reference VARCHAR(48) NOT NULL,
    payment_channel VARCHAR(40) NOT NULL DEFAULT 'DEMO_CHECKOUT',
    payer_display_name VARCHAR(120) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status ENUM('DEMO_PAID', 'DEMO_REFUNDED', 'FAILED') NOT NULL DEFAULT 'DEMO_PAID',
    note VARCHAR(255) NOT NULL DEFAULT 'Simulated demo payment - no real card data collected',
    processed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_payment_demo_purchase (purchase_id),
    UNIQUE KEY uk_payment_demo_ref (demo_reference),
    CONSTRAINT fk_payment_demo_purchase FOREIGN KEY (purchase_id) REFERENCES ticket_purchases (id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_demo_amount CHECK (amount >= 0.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. In-App Notifications
CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    event_id BIGINT NULL,
    sender_id BIGINT NULL,
    category ENUM('ANNOUNCEMENT', 'REGISTRATION', 'PURCHASE', 'WAITLIST', 'APPROVAL', 'SYSTEM') NOT NULL,
    title VARCHAR(160) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_notifications_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE SET NULL,
    CONSTRAINT fk_notifications_sender FOREIGN KEY (sender_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_notifications_user_read (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. System Activity Audit Log
CREATE TABLE system_activities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_id BIGINT NULL,
    actor_name VARCHAR(120) NOT NULL,
    actor_role VARCHAR(30) NOT NULL,
    activity_type VARCHAR(40) NOT NULL,
    entity_type VARCHAR(40) NOT NULL,
    entity_id BIGINT NULL,
    summary VARCHAR(300) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_activities_actor FOREIGN KEY (actor_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_activities_created (created_at DESC),
    INDEX idx_activities_type (activity_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Configurable System Settings
CREATE TABLE system_settings (
    setting_key VARCHAR(80) NOT NULL,
    setting_value VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL,
    updated_by BIGINT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (setting_key),
    CONSTRAINT fk_settings_updater FOREIGN KEY (updated_by) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. Event Waitlist Entries (Innovation Feature)
CREATE TABLE waitlist_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    ticket_type_id BIGINT NOT NULL,
    attendee_id BIGINT NOT NULL,
    requested_quantity INT NOT NULL DEFAULT 1,
    status ENUM('WAITING', 'PROMOTED', 'CANCELLED', 'EXPIRED') NOT NULL DEFAULT 'WAITING',
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    promoted_at DATETIME NULL,
    notes VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_waitlist_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_waitlist_ticket_type FOREIGN KEY (ticket_type_id) REFERENCES ticket_types (id) ON DELETE CASCADE,
    CONSTRAINT fk_waitlist_attendee FOREIGN KEY (attendee_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_waitlist_qty CHECK (requested_quantity >= 1),
    INDEX idx_waitlist_fifo (ticket_type_id, status, joined_at, id),
    INDEX idx_waitlist_attendee (attendee_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
