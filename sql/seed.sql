-- Online Event Management System - Sample Development Seed Data
-- Clearly labeled development-only demo accounts:
--   Admin:     admin@eventflow.local      / Admin@123
--   Organizer: organizer@eventflow.local  / Organizer@123
--   Organizer: maya.organizer@eventflow.local / Organizer@123
--   Attendee:  attendee@eventflow.local   / Attendee@123
--   Attendee:  rohan@eventflow.local      / Attendee@123
--   Attendee:  priya@eventflow.local      / Attendee@123

USE online_event_manager;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE waitlist_entries;
TRUNCATE TABLE system_activities;
TRUNCATE TABLE notifications;
TRUNCATE TABLE payment_demo_records;
TRUNCATE TABLE ticket_purchases;
TRUNCATE TABLE registrations;
TRUNCATE TABLE ticket_types;
TRUNCATE TABLE events;
TRUNCATE TABLE system_settings;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Users
INSERT INTO users (id, full_name, email, password_hash, role, status, city, age_band, notifications_opt_in) VALUES
(1, 'Ananya Sharma (Admin)', 'admin@eventflow.local', '$2a$10$VRaVTv/ts.Ay4w4ggMoDv.Q0dmiO6YhYl2A2qUK/Pp20awZc8O8Ye', 'ADMIN', 'ACTIVE', 'Bengaluru', 'AGE_25_34', TRUE),
(2, 'Vikram Patel (Organizer)', 'organizer@eventflow.local', '$2a$10$7Cu3t1NtOOUu0nk5KWkVNOWUSEFlIK/z2Klqg4jA4mBwmoUNNa/DS', 'ORGANIZER', 'ACTIVE', 'Mumbai', 'AGE_25_34', TRUE),
(3, 'Maya Nair (Organizer)', 'maya.organizer@eventflow.local', '$2a$10$7Cu3t1NtOOUu0nk5KWkVNOWUSEFlIK/z2Klqg4jA4mBwmoUNNa/DS', 'ORGANIZER', 'ACTIVE', 'Delhi', 'AGE_35_44', TRUE),
(4, 'Aarav Verma', 'attendee@eventflow.local', '$2a$10$tHfgL.K21s6YZC9A2EWyyeHE57XbT8aQ8u4tWNkn5JnpwxnI2wu4a', 'ATTENDEE', 'ACTIVE', 'Bengaluru', 'AGE_18_24', TRUE),
(5, 'Rohan Kulkarni', 'rohan@eventflow.local', '$2a$10$tHfgL.K21s6YZC9A2EWyyeHE57XbT8aQ8u4tWNkn5JnpwxnI2wu4a', 'ATTENDEE', 'ACTIVE', 'Pune', 'AGE_25_34', TRUE),
(6, 'Priya Iyer', 'priya@eventflow.local', '$2a$10$tHfgL.K21s6YZC9A2EWyyeHE57XbT8aQ8u4tWNkn5JnpwxnI2wu4a', 'ATTENDEE', 'ACTIVE', 'Chennai', 'NOT_PROVIDED', TRUE);

-- 2. System Settings
INSERT INTO system_settings (setting_key, setting_value, description, updated_by) VALUES
('site_name', 'EventFlow — Online Event Manager', 'Platform display title shown in navigation and headers', 1),
('max_tickets_per_order', '6', 'Maximum number of tickets an attendee can purchase in a single order', 1),
('allow_public_registration', 'true', 'Allow new attendees to create accounts via public self-registration', 1),
('auto_promote_waitlist', 'true', 'Automatically promote eligible waitlisted attendees when tickets are cancelled', 1),
('activity_refresh_seconds', '10', 'Polling interval in seconds for Admin live system activity view', 1),
('maintenance_banner', '', 'Optional banner displayed across the application when non-empty', 1);

-- 3. Events (using dynamic future dates relative to CURDATE())
INSERT INTO events (id, organizer_id, title, category, description, event_date, start_time, end_time, registration_deadline, venue, city, capacity, status, reviewed_by, review_decision_note, reviewed_at) VALUES
(1, 2, 'Java & Cloud Engineering Summit 2027', 'Technology',
 'A full-day technical conference covering Java 17+, Jakarta EE, high-throughput JDBC patterns, distributed systems, and cloud-native deployment architectures.',
 DATE_ADD(CURDATE(), INTERVAL 18 DAY), '09:30:00', '17:30:00',
 DATE_ADD(NOW(), INTERVAL 16 DAY),
 'NIMHANS Convention Centre, Hosur Road', 'Bengaluru', 220, 'APPROVED', 1, 'Approved: Complete agenda and venue verified.', NOW()),

(2, 2, 'Design Systems & Product Craft Workshop', 'Workshop',
 'Hands-on interactive workshop on accessible UI architecture, responsive Bootstrap layouts, and frontend-backend integration for engineering teams.',
 DATE_ADD(CURDATE(), INTERVAL 10 DAY), '14:00:00', '18:00:00',
 DATE_ADD(NOW(), INTERVAL 8 DAY),
 'WeWork Enam Sambhav, Bandra Kurla Complex', 'Mumbai', 40, 'APPROVED', 1, 'Approved: Capacity and ticket tiers look balanced.', NOW()),

(3, 3, 'Indie Acoustic Night & Creators Mixer', 'Music & Culture',
 'Evening showcase featuring independent acoustic artists, community networking, and curated local food stalls under an open-air pavilion.',
 DATE_ADD(CURDATE(), INTERVAL 25 DAY), '18:30:00', '22:00:00',
 DATE_ADD(NOW(), INTERVAL 23 DAY),
 'Sunder Nursery Amphitheatre', 'Delhi', 150, 'APPROVED', 1, 'Approved for public listing.', NOW()),

(4, 3, 'FinTech Security & Zero-Trust Forum', 'Business',
 'Executive panel and architecture deep dives on application security, CSRF defenses, cryptographic auth, and audit logging.',
 DATE_ADD(CURDATE(), INTERVAL 32 DAY), '10:00:00', '16:00:00',
 DATE_ADD(NOW(), INTERVAL 29 DAY),
 'Hyderabad International Convention Centre', 'Hyderabad', 120, 'PENDING_APPROVAL', NULL, NULL, NULL),

(5, 2, 'Campus Hackathon Spring Edition', 'Technology',
 '24-hour collaborative software engineering sprint for university builders and early-career developers.',
 DATE_ADD(CURDATE(), INTERVAL 40 DAY), '09:00:00', '21:00:00',
 DATE_ADD(NOW(), INTERVAL 35 DAY),
 'IIT Madras Research Park', 'Chennai', 180, 'DRAFT', NULL, NULL, NULL),

(6, 3, 'Unverified Pop-Up Expo', 'Community',
 'Community pop-up showcase awaiting complete venue confirmation.',
 DATE_ADD(CURDATE(), INTERVAL 14 DAY), '11:00:00', '15:00:00',
 DATE_ADD(NOW(), INTERVAL 12 DAY),
 'TBD Pavilion', 'Pune', 60, 'REJECTED', 1, 'Rejected: Please confirm a finalized venue address before resubmitting.', NOW());

-- 4. Ticket Types (Note: Event 2 "Hands-On Seat" is SOLD OUT so Waitlist is immediately demonstrable!)
INSERT INTO ticket_types (id, event_id, name, description, price, total_quantity, available_quantity, max_per_order, sales_end_at) VALUES
(1, 1, 'Standard Conference Pass', 'Full access to all keynotes, technical tracks, and lunch.', 499.00, 150, 146, 5, DATE_ADD(NOW(), INTERVAL 16 DAY)),
(2, 1, 'VIP Architect Pass', 'Front-row seating, speaker lounge access, and workshop kit.', 1299.00, 50, 48, 3, DATE_ADD(NOW(), INTERVAL 16 DAY)),
(3, 1, 'Student Community Pass', 'Subsidized entry for students (valid ID at check-in).', 0.00, 20, 19, 2, DATE_ADD(NOW(), INTERVAL 15 DAY)),
(4, 2, 'Hands-On Workshop Seat', 'Includes workstation power, workbook, and refreshments.', 799.00, 2, 0, 2, DATE_ADD(NOW(), INTERVAL 8 DAY)),
(5, 3, 'General Lawn Entry', 'Open seating amphitheatre admission.', 350.00, 120, 118, 6, DATE_ADD(NOW(), INTERVAL 23 DAY)),
(6, 3, 'Backstage Lounge Pass', 'Priority entry and artist meet-and-greet lounge.', 950.00, 30, 30, 4, DATE_ADD(NOW(), INTERVAL 23 DAY)),
(7, 4, 'Delegate Pass', 'Full forum access pending admin approval.', 650.00, 120, 120, 4, DATE_ADD(NOW(), INTERVAL 29 DAY));

-- 5. Registrations
INSERT INTO registrations (id, event_id, attendee_id, registration_code, status, notes, registered_at) VALUES
(1, 1, 4, 'REG-EV1-AARAV01', 'CONFIRMED', 'Excited for JDBC and architecture sessions.', NOW()),
(2, 1, 5, 'REG-EV1-ROHAN02', 'CONFIRMED', 'Attending with team.', NOW()),
(3, 2, 5, 'REG-EV2-ROHAN03', 'CONFIRMED', 'Booked workshop seats (currently sold out!).', NOW()),
(4, 3, 6, 'REG-EV3-PRIYA04', 'CONFIRMED', NULL, NOW()),
(5, 2, 4, 'REG-EV2-AARAV05', 'WAITLISTED', 'Waiting for 1 Hands-On Workshop Seat.', NOW());

-- 6. Ticket Purchases
INSERT INTO ticket_purchases (id, registration_id, event_id, attendee_id, ticket_type_id, quantity, unit_price, total_amount, ticket_code, status, purchased_at) VALUES
(1, 1, 1, 4, 1, 2, 499.00, 998.00, 'TKT-2026-1001', 'ACTIVE', NOW()),
(2, 2, 1, 5, 2, 2, 1299.00, 2598.00, 'TKT-2026-1002', 'ACTIVE', NOW()),
(3, 3, 2, 5, 4, 2, 799.00, 1598.00, 'TKT-2026-1003', 'ACTIVE', NOW()),
(4, 4, 3, 6, 5, 2, 350.00, 700.00, 'TKT-2026-1004', 'ACTIVE', NOW());

-- 7. Demo Payment Records (Zero card data)
INSERT INTO payment_demo_records (id, purchase_id, demo_reference, payment_channel, payer_display_name, amount, status, note) VALUES
(1, 1, 'DEMO-PAY-9001', 'DEMO_CHECKOUT', 'Aarav Verma', 998.00, 'DEMO_PAID', 'Simulated demo payment - no real card data collected'),
(2, 2, 'DEMO-PAY-9002', 'DEMO_CHECKOUT', 'Rohan Kulkarni', 2598.00, 'DEMO_PAID', 'Simulated demo payment - no real card data collected'),
(3, 3, 'DEMO-PAY-9003', 'DEMO_CHECKOUT', 'Rohan Kulkarni', 1598.00, 'DEMO_PAID', 'Simulated demo payment - no real card data collected'),
(4, 4, 'DEMO-PAY-9004', 'DEMO_CHECKOUT', 'Priya Iyer', 700.00, 'DEMO_PAID', 'Simulated demo payment - no real card data collected');

-- 8. Waitlist Entries (Event 2, Ticket Type 4 is sold out; Aarav #1, Priya #2)
INSERT INTO waitlist_entries (id, event_id, ticket_type_id, attendee_id, requested_quantity, status, joined_at, notes) VALUES
(1, 2, 4, 4, 1, 'WAITING', DATE_SUB(NOW(), INTERVAL 2 HOUR), 'Interested in 1 seat if anyone cancels.'),
(2, 2, 4, 6, 1, 'WAITING', DATE_SUB(NOW(), INTERVAL 1 HOUR), 'Can attend on short notice.');

-- 9. Notifications
INSERT INTO notifications (user_id, event_id, sender_id, category, title, message, is_read) VALUES
(2, 1, 1, 'APPROVAL', 'Event Approved: Java & Cloud Engineering Summit 2027', 'Your event has been approved by the Administrator and is now live for attendees.', FALSE),
(2, 6, 1, 'APPROVAL', 'Event Needs Revision: Unverified Pop-Up Expo', 'Rejected: Please confirm a finalized venue address before resubmitting.', FALSE),
(4, 1, 2, 'ANNOUNCEMENT', 'Welcome to Java & Cloud Engineering Summit 2027!', 'Doors open at 09:00 AM. Bring a photo ID and your EventFlow ticket code.', FALSE),
(4, 2, NULL, 'WAITLIST', 'Waitlist Joined: Design Systems & Product Craft Workshop', 'You are currently #1 in queue for Hands-On Workshop Seat. You will be automatically notified if a spot opens.', FALSE),
(5, 2, 2, 'PURCHASE', 'Ticket Confirmed: TKT-2026-1003', 'Your demo checkout (DEMO-PAY-9003) for 2x Hands-On Workshop Seat is confirmed.', TRUE);

-- 10. System Activities
INSERT INTO system_activities (actor_id, actor_name, actor_role, activity_type, entity_type, entity_id, summary) VALUES
(1, 'Ananya Sharma (Admin)', 'ADMIN', 'SETTINGS_UPDATED', 'SYSTEM_SETTING', NULL, 'Initialized platform system settings and waitlist auto-promotion.'),
(2, 'Vikram Patel (Organizer)', 'ORGANIZER', 'EVENT_SUBMITTED', 'EVENT', 1, 'Submitted "Java & Cloud Engineering Summit 2027" for admin approval.'),
(1, 'Ananya Sharma (Admin)', 'ADMIN', 'EVENT_APPROVED', 'EVENT', 1, 'Approved event "Java & Cloud Engineering Summit 2027".'),
(3, 'Maya Nair (Organizer)', 'ORGANIZER', 'EVENT_SUBMITTED', 'EVENT', 4, 'Submitted "FinTech Security & Zero-Trust Forum" for admin review.'),
(4, 'Aarav Verma', 'ATTENDEE', 'TICKET_PURCHASED', 'TICKET_PURCHASE', 1, 'Purchased 2x Standard Conference Pass (DEMO-PAY-9001).'),
(5, 'Rohan Kulkarni', 'ATTENDEE', 'TICKET_PURCHASED', 'TICKET_PURCHASE', 3, 'Purchased 2x Hands-On Workshop Seat (DEMO-PAY-9003).'),
(4, 'Aarav Verma', 'ATTENDEE', 'WAITLIST_JOINED', 'WAITLIST', 1, 'Joined waitlist for "Design Systems & Product Craft Workshop" (1 seat).');
