# Online Event Management System (EventFlow)

A full-stack Java 17 web application built with **Jakarta Servlets 6.0**, **JSP/JSTL 3.0**, **Bootstrap 5.3**, **Chart.js**, and direct **MySQL 8.0 JDBC** persistence (using `PreparedStatement`, explicit DAO interfaces, and ACID transactions).

---

## 1. Key Implemented Features

### Administrator
- **User & Role Governance (`/admin/users`)**: Create, edit, search, filter, activate/deactivate, and safely delete/disable accounts; provision `ORGANIZER` or `ADMIN` accounts and promote attendees.
- **Event Approval Workflow (`/admin/events`)**: Review submitted events (`PENDING_APPROVAL`), approve or reject with mandatory rejection decision notes, record reviewer metadata, and notify organizers.
- **Dashboard & Analytics (`/admin/dashboard`)**: Summary metrics, Chart.js doughnut (events by status) and bar chart (ticket sales by event), and per-event registration/demo-revenue table.
- **Live System Activity Log (`/admin/activity`, `/admin/activity/feed`)**: Audit trail recording registrations, submissions, approvals, purchases, cancellations, waitlist events, and setting changes with configurable periodic auto-refresh polling.
- **System Settings (`/admin/settings`)**: Configure site name, global max tickets per order, public registration toggle, waitlist auto-promotion toggle, activity polling interval, and maintenance banner.

### Event Organizer
- **Event Management (`/organizer/events`)**: Create, edit, submit for approval, and cancel events with title, category, description, date, start/end time, registration deadline, venue, city, capacity, and status tracking.
- **Ticket Tiers (`/organizer/tickets`)**: Create, edit, and remove unused ticket tiers with pricing, total/available inventory, per-order limits, and sales end timestamps.
- **Statistics, Demographics & Waitlist (`/organizer/analytics`)**: View registrations, revenue, Chart.js sales breakdown, **privacy-conscious aggregate demographics** (City and Age Band buckets including `"Not provided"` without exposing individual PII), and live FIFO waitlist queues.
- **Announcements (`/organizer/announcements`)**: Broadcast in-app notifications to all confirmed attendees of an event.
- **Upcoming Deadlines (`/organizer/dashboard`)**: Track upcoming events and registration deadlines.

### Attendee
- **Event Discovery (`/events`, `/events/detail`)**: Browse approved events only, search by keyword, filter by category/city, sort by date/price/popularity, and inspect live ticket availability.
- **Registration & Demo Checkout (`/attendee/checkout`, `/attendee/purchase`)**: Enforce approval status, deadlines, per-tier caps, and global order caps server-side; complete a **clearly labeled Demo Payment Flow** (zero card numbers collected or stored).
- **Tickets & Cancellations (`/attendee/tickets`)**: View passes with unique `ticket_code` and `demo_reference`, registration history, and cancel active purchases (marked `DEMO_REFUNDED` and restoring inventory).
- **In-App Notifications (`/attendee/notifications`)**: Receive purchase receipts, organizer announcements, and waitlist alerts with unread badge counts.
- **Profile & Preferences (`/attendee/profile`)**: Update name, optional city/age band, notification preference, and password.

### Innovation Feature: Transactional Event Waitlist
- When a ticket tier sells out (`available_quantity = 0`), attendees can join the **Event Waitlist** (`/attendee/waitlist/join`) and see their live FIFO queue position (`#1`, `#2`, ...).
- Organizers inspect the waitlist queue per event on `/organizer/analytics`.
- When an attendee cancels a ticket (`/attendee/tickets/cancel`), `TicketingAndWaitlistService.cancelPurchaseAndPromoteWaitlist` executes a **single JDBC transaction** (`SELECT ... FOR UPDATE`) that restores ticket inventory, finds the next eligible `WAITING` entry (`requested_quantity <= available_quantity`), creates a confirmed registration and demo ticket reservation, marks the waitlist entry `PROMOTED`, notifies the promoted attendee, and records `WAITLIST_PROMOTED` in `system_activities`.

---

## 2. Explicit Assumptions
1. **External Database Only**: Uses a real external **MySQL 8.0 Server** (`online_event_manager` database); no embedded/in-memory database (such as H2 or SQLite) is used.
2. **Demo Payment Flow**: Payments are simulated via `payment_demo_records` (`DEMO_CHECKOUT`, `DEMO_WALLET`, `DEMO_INSTANT_PASS`, `WAITLIST_AUTO_PROMOTION`). No real card numbers, CVVs, or payment gateway charges occur.
3. **In-App Notifications**: Organizer announcements, approval decisions, receipts, and waitlist promotions are delivered via the `notifications` table and the Attendee notification inbox.
4. **Role Security**: Public self-registration (`/register`) strictly creates `ATTENDEE` accounts. `ORGANIZER` and `ADMIN` roles are provisioned or promoted exclusively by an `ADMIN` via `/admin/users`.

---

## 3. Architecture & Project Structure

```text
online-event-manager/
├── pom.xml                                  # Maven build (Java 17, WAR + Embedded Tomcat 10.1 + JUnit 5)
├── run-local.ps1                            # Windows PowerShell launcher
├── .env.example / config.example.properties # Non-secret config templates
├── sql/
│   ├── schema.sql                           # MySQL 8.0 relational schema (10 tables, FKs, checks, indexes)
│   └── seed.sql                             # Sample development data & demo accounts
└── src/
    ├── main/
    │   ├── java/com/eventmanager/
    │   │   ├── config/                      # AppConfig, ConnectionProvider, TransactionManager
    │   │   ├── dao/ & dao/jdbc/             # 9 DAO interfaces + PreparedStatement JDBC implementations
    │   │   ├── exception/                   # AppException hierarchy
    │   │   ├── filter/                      # SecurityHeadersFilter, CsrfFilter, AuthorizationFilter
    │   │   ├── listener/                    # AppContextListener
    │   │   ├── model/                       # Domain classes, DTOs, enums, Identifiable interface
    │   │   ├── server/                      # TomcatLauncher (Embedded Apache Tomcat 10.1)
    │   │   ├── service/                     # Auth, User, Event, Setting, Dashboard, TicketingAndWaitlist
    │   │   ├── servlet/                     # Jakarta Servlets for Public, Admin, Organizer, Attendee
    │   │   └── util/                        # PasswordUtil (BCrypt), CsrfTokenUtil, ValidationUtil, DateTimeUtil, JsonUtil
    │   └── webapp/
    │       ├── WEB-INF/web.xml              # Filter ordering & safe error pages (403, 404, 500)
    │       ├── WEB-INF/jsp/                 # Bootstrap 5 JSP views organized by role + shared header/footer
    │       └── assets/                      # Custom CSS & client validation JS
    └── test/java/com/eventmanager/          # JUnit 5 automated test suite
```

---

## 4. Configuration & Environment Variables

Database credentials are never committed to source control. Configure them using **environment variables**, a gitignored `.env` file (copied from `.env.example`), or `config.local.properties` (copied from `config.example.properties`):

| Variable | Property Key | Default | Description |
|---|---|---|---|
| `DB_HOST` | `db.host` | `localhost` | MySQL host |
| `DB_PORT` | `db.port` | `3306` | MySQL port |
| `DB_NAME` | `db.name` | `online_event_manager` | Target database name |
| `DB_URL` | `db.url` | Derived from host/port/db | Full JDBC URL override |
| `DB_USER` | `db.user` | `root` | MySQL username |
| `DB_PASSWORD` | `db.password` | *(empty)* | MySQL password |
| `APP_PORT` | `app.port` | `8080` | Local Tomcat HTTP port |

---

## 5. Prerequisites, Database Setup & Run Instructions

### Prerequisites
- **Java 17+** (verified with Java 17 target release)
- **Apache Maven 3.9+** (or bundled IntelliJ Maven)
- **MySQL Server 8.0** running on `localhost:3306`

### Step 1: Initialize MySQL Database
```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/seed.sql
```

### Step 2: Configure Local Database Credentials
Copy `.env.example` to `.env` and set `DB_USER` and `DB_PASSWORD`:
```powershell
Copy-Item .env.example .env
# Edit .env with your MySQL username and password
```

### Step 3: Run Automated Tests & Package WAR
```bash
mvn test package
```
- Runs JUnit 5 unit tests and builds `target/online-event-manager.war`.

### Step 4: Launch on Localhost
- **Option A — Embedded Apache Tomcat 10.1 (fastest local run):**
  ```powershell
  .\run-local.ps1
  # or: mvn compile exec:java
  ```
  Open `http://localhost:8080/` in your browser.
- **Option B — Standalone Apache Tomcat 10.1:**
  Deploy `target/online-event-manager.war` to Tomcat's `webapps/` folder with `DB_USER` and `DB_PASSWORD` environment variables set.

---

## 6. Development-Only Demonstration Accounts

> **Warning:** For local evaluation/development only. Change or remove these accounts before any production use.

| Role | Email | Password | Highlights in Seed Data |
|---|---|---|---|
| **Admin** | `admin@eventflow.local` | `Admin@123` | Reviews pending event #4 (`FinTech Security & Zero-Trust Forum`) |
| **Organizer** | `organizer@eventflow.local` | `Organizer@123` | Owns Summit (#1), Sold-Out Workshop (#2), Draft Hackathon (#5) |
| **Organizer** | `maya.organizer@eventflow.local` | `Organizer@123` | Owns Acoustic Night (#3) & Pending Forum (#4) |
| **Attendee** | `attendee@eventflow.local` | `Attendee@123` | Holds Summit ticket + Waitlist **#1** on Sold-Out Workshop (#2) |
| **Attendee** | `rohan@eventflow.local` | `Attendee@123` | Holds the 2 tickets for Sold-Out Workshop (#2) — cancel to trigger waitlist promotion! |

---

## 7. Rubric Mapping & Review Evidence (50 Marks Total)

### Review 1 — Design, Core Java, JDBC & Servlets (33 Marks)

| Criterion | Marks | Implementation & Demonstration Evidence |
|---|---:|---|
| **Problem Understanding & Solution Design** | 8 | Full role separation (Admin, Organizer, Attendee), explicit assumptions, 10-table normalized MySQL schema (`sql/schema.sql`), end-to-end event lifecycle (`DRAFT -> PENDING_APPROVAL -> APPROVED/REJECTED -> CANCELLED`), and layered Servlet -> Service -> DAO architecture. |
| **Core Java Concepts** | 10 | **Interfaces**: `Identifiable`, `ConnectionProvider`, `TransactionManager`, 9 DAO interfaces. **Enums with state/labels**: `Role`, `UserStatus`, `EventStatus`, `RegistrationStatus`, `PaymentStatus`, `WaitlistStatus`, `AgeBand`, `NotificationCategory`, `ActivityType`. **Encapsulation & DTOs**: `model/*`. **Custom Exceptions**: `AppException` hierarchy (`exception/*`). **Collections & Streams**: `List`, `Map`, `LinkedHashMap`, `Optional`, Stream aggregations. **Date/Time API**: `java.time.LocalDate`, `LocalTime`, `LocalDateTime` (`DateTimeUtil`, deadline checks). |
| **Database Integration (JDBC)** | 8 | Direct MySQL 8.0 JDBC via `MySqlConnectionProvider`, `AbstractJdbcDao`, and 9 `Jdbc*Dao` classes. All inputs bound via `PreparedStatement`, resources closed with `try-with-resources`, relational FKs/checks/indexes in `sql/schema.sql`, and explicit multi-DAO ACID transactions (`conn.setAutoCommit(false)`, `FOR UPDATE`, `commit()`, `rollback()`) in `JdbcTransactionManager` and `TicketingAndWaitlistService`. |
| **Servlets & Web Integration** | 7 | Jakarta Servlet 6.0 controllers (`HomeServlet`, `AuthServlet`, `PublicEventsServlet`, 5 Admin servlets, 5 Organizer servlets, 5 Attendee servlets), ordered filter chain in `WEB-INF/web.xml` (`SecurityHeadersFilter`, `CsrfFilter`, `AuthorizationFilter`), `AppContextListener`, JSTL 3.0 JSP views (`<c:out>` XSS escaping), Bootstrap 5 responsive UI, and Chart.js visualizations. |

### Review 2 — Quality, Testing, Teamwork & Innovation (17 Marks)

| Criterion | Marks | Implementation & Demonstration Evidence |
|---|---:|---|
| **Code Quality & Testing** | 10 | Modular package separation, shared `BaseServlet` and `AbstractJdbcDao` helpers, BCrypt password hashing (`PasswordUtil`), CSRF token filter (`CsrfFilter`), server + client validation, custom error pages (`403.jsp`, `404.jsp`, `500.jsp`), and JUnit 5 tests (`PasswordUtilTest`, `ValidationUtilTest`, `CsrfTokenUtilTest`, `AuthAndUserServiceTest`, `TicketingAndWaitlistServiceTest`). |
| **Teamwork & Collaboration** | 5 | Contribution matrix template provided below for the 3–4 team members to record their actual commits, reviewed PRs, and modules. |
| **Innovation / Extra Effort** | 2 | **Transactional Event Waitlist**: Sold-out tier waitlist signup (`/attendee/waitlist/join`), live FIFO queue position (`#1`, `#2`), organizer queue table (`/organizer/analytics`), and automatic atomic promotion + notification + activity logging when tickets are cancelled (`TicketingAndWaitlistService.cancelPurchaseAndPromoteWaitlist`). |

### Team Contribution-Matrix Template (Fill In Actual Team Contributions)

| Team Member Name | Role / Owned Modules | Key Responsibilities | Verifiable Evidence (Git Commits / PRs / Reviews / Completed Tasks) |
|---|---|---|---|
| *Member 1 (TBD)* | *e.g., Database & JDBC DAOs* | *Schema, seed data, DAO implementations* | *Commit hashes / PR # / test results* |
| *Member 2 (TBD)* | *e.g., Auth, Filters & Admin* | *Security filters, Admin approval & settings* | *Commit hashes / PR # / code review links* |
| *Member 3 (TBD)* | *e.g., Organizer & Analytics* | *Event lifecycle, ticket tiers, demographics* | *Commit hashes / PR # / verification notes* |
| *Member 4 (Optional)* | *e.g., Attendee, Waitlist & QA* | *Checkout demo, waitlist promotion, JUnit tests* | *Commit hashes / PR # / test execution logs* |

---

## 8. Verified Workflows & Live Demonstration Guide

1. **Automated Unit Tests (`mvn test`)**: Verifies password hashing, input validation, CSRF token generation, public Attendee-only registration enforcement, safe user deactivation, and full ticket purchase -> sold-out waitlist -> cancellation -> automatic waitlist promotion.
2. **Admin Workflow**: Sign in as `admin@eventflow.local` -> inspect charts on `/admin/dashboard` -> approve pending event #4 on `/admin/events` -> provision a new Organizer on `/admin/users` -> watch live polling updates on `/admin/activity`.
3. **Organizer Workflow**: Sign in as `organizer@eventflow.local` -> create/edit an event -> configure ticket tiers on `/organizer/tickets` -> submit for approval -> inspect aggregate city/age-band charts and waitlist queue on `/organizer/analytics` -> send an in-app announcement on `/organizer/announcements`.
4. **Attendee & Waitlist Promotion Demo**:
   - Sign in as `rohan@eventflow.local` -> open **Tickets & Waitlist** -> cancel the `Hands-On Workshop Seat` purchase for *Design Systems & Product Craft Workshop*.
   - Immediately, inventory restores and `attendee@eventflow.local` (who was Waitlist **#1**) is transactionally promoted to `CONFIRMED` with a `WAITLIST_AUTO_PROMOTION` demo pass and a new unread waitlist notification!

---

## 9. Troubleshooting

- **`Access denied for user 'root'@'localhost'`**: Set `DB_USER` and `DB_PASSWORD` in `.env` or environment variables matching your local MySQL 8.0 credentials.
- **`Unknown database 'online_event_manager'`**: Run `mysql -u root -p < sql/schema.sql` before starting the server.
- **Port 8080 already in use**: Set `APP_PORT=8081` (or another free port) in `.env`.
