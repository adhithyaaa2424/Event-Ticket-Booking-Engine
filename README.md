# Concurrent Event Ticket Booking Engine

A high-concurrency event ticket booking engine built with Spring Boot 3.5.x, Java 25, MySQL 8, and React 18+ with Vite and Tailwind CSS.

## Repository

https://github.com/adhithyaaa2424/Event-Ticket-Booking-Engine.git

## Project Overview

The Concurrent Event Ticket Booking Engine enables users to browse events, select seats, lock them temporarily, and confirm bookings within a 180-second window. The system uses JPA optimistic locking (`@Version`) to prevent double-booking of seats under concurrent access, with automatic release of expired locks via a scheduled cleanup task.

## Features

- Display available events/shows with title, venue, show time, and ticket price
- Display seats for a selected show in a 5 x 8 grid (rows A–E, seats 1–8)
- Select and deselect multiple seats
- Lock selected seats temporarily (180-second TTL)
- Prevent two users from booking the same seat (optimistic locking, HTTP 409 on conflict)
- Confirm a reservation within 180 seconds with a unique UUID booking reference
- Automatic release of expired locks every 30 seconds
- Seat availability updates when other users reserve seats (4-second polling)
- Countdown timer showing remaining lock time
- Booking confirmation modal with booking reference, show, venue, seats, amount, status, and timestamp
- Copy booking reference to clipboard
- Responsive, professional UI with dark theme
- Error and success notifications (toasts)

## Technology Stack

### Backend
- Java 25
- Spring Boot 3.5.16
- Spring Web
- Spring Data JPA
- Spring Validation
- Lombok
- MySQL 8 (Connector/J)
- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc
- Maven

### Frontend
- React 18.3
- Vite 5
- Tailwind CSS
- Axios
- Lucide React
- Vitest
- React Testing Library

### Architecture
Layered Spring Boot backend and component-based React frontend. The backend exposes REST APIs at `http://localhost:8080/api`; the frontend consumes them via Axios.

## Project Directory Structure

```
Event_Ticket_Booking_Machine/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/ticketbooking/
│       │   │   ├── TicketBookingApplication.java
│       │   │   ├── config/CorsConfig.java
│       │   │   ├── controller/
│       │   │   │   ├── BookingController.java
│       │   │   │   └── ShowController.java
│       │   │   ├── dto/
│       │   │   │   ├── request/
│       │   │   │   │   ├── BookingConfirmRequestDTO.java
│       │   │   │   │   └── SeatLockRequestDTO.java
│       │   │   │   └── response/
│       │   │   │       ├── ApiErrorResponseDTO.java
│       │   │   │       ├── BookingResponseDTO.java
│       │   │   │       ├── SeatResponseDTO.java
│       │   │   │       └── ShowResponseDTO.java
│       │   │   ├── entity/
│       │   │   │   ├── Booking.java
│       │   │   │   ├── Seat.java
│       │   │   │   └── Show.java
│       │   │   ├── enums/
│       │   │   │   ├── BookingStatus.java
│       │   │   │   └── SeatStatus.java
│       │   │   ├── exception/
│       │   │   │   ├── GlobalExceptionHandler.java
│       │   │   │   ├── ResourceNotFoundException.java
│       │   │   │   └── SeatUnavailableException.java
│       │   │   ├── repository/
│       │   │   │   ├── BookingRepository.java
│       │   │   │   ├── SeatRepository.java
│       │   │   │   └── ShowRepository.java
│       │   │   ├── service/
│       │   │   │   ├── BookingService.java
│       │   │   │   ├── SeatLockCleanupService.java
│       │   │   │   └── ShowService.java
│       │   │   └── seeder/
│       │   │       └── DataSeeder.java
│       │   └── resources/
│       │       └── application.properties
│       └── test/
│           └── java/com/ticketbooking/
│               └── service/
│                   ├── BookingIntegrationTest.java
│                   └── BookingServiceTest.java
├── frontend/
│   ├── index.html
│   ├── package.json
│   ├── package-lock.json
│   ├── postcss.config.js
│   ├── tailwind.config.js
│   └── vite.config.js
│   └── src/
│       ├── api/api.js
│       ├── App.jsx
│       ├── index.css
│       ├── main.jsx
│       ├── components/
│       │   ├── BookingModal.jsx
│       │   ├── BookingSummary.jsx
│       │   ├── Header.jsx
│       │   ├── LoadingSpinner.jsx
│       │   ├── SeatGrid.jsx
│       │   ├── SeatLegend.jsx
│       │   ├── ShowSelector.jsx
│       │   └── Toast.jsx
│       ├── hooks/
│       │   ├── useCountdown.js
│       │   └── useSeatPolling.js
│       └── test/
│           ├── SeatGrid.test.jsx
│           ├── api.test.js
│           ├── setup.js
│           ├── useCountdown.test.jsx
│           └── useSeatPolling.test.jsx
├── .gitignore
└── README.md
```

## Database Schema

### Table: `shows`

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| title | VARCHAR | NOT NULL |
| venue | VARCHAR | NOT NULL |
| show_time | DATETIME | NOT NULL |
| ticket_price | DECIMAL(10,2) | NOT NULL |

### Table: `seats`

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| show_id | BIGINT | FK → shows(id), NOT NULL |
| seat_number | VARCHAR | NOT NULL |
| status | VARCHAR | NOT NULL (AVAILABLE/LOCKED/BOOKED) |
| locked_at | DATETIME | NULLABLE |
| locked_by_user | VARCHAR | NULLABLE |
| version | BIGINT | NOT NULL (@Version for optimistic locking) |

Constraints:
- UNIQUE (show_id, seat_number)
- INDEX on show_id, status, locked_at

### Table: `bookings`

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| booking_reference | VARCHAR(36) | UNIQUE, NOT NULL |
| user_name | VARCHAR | NOT NULL |
| show_id | BIGINT | NOT NULL |
| seat_numbers | VARCHAR(500) | NOT NULL (comma-separated) |
| total_amount | DECIMAL(10,2) | NOT NULL |
| status | VARCHAR | NOT NULL (PENDING/CONFIRMED/CANCELLED) |
| created_at | DATETIME | NOT NULL |

Indexes on show_id, booking_reference (unique), status, created_at.

## MySQL Setup

1. Install MySQL 8.x
2. Create the database and user:

```sql
CREATE DATABASE ticket_booking_db;
CREATE USER 'ticketuser'@'localhost' IDENTIFIED BY 'ticketpass';
GRANT ALL PRIVILEGES ON ticket_booking_db.* TO 'ticketuser'@'localhost';
FLUSH PRIVILEGES;
```

## Environment Variables

| Variable | Description | Example |
|---|---|---|
| `DB_USERNAME` | MySQL username | `ticketuser` |
| `DB_PASSWORD` | MySQL password | `ticketpass` |

These are referenced in `backend/src/main/resources/application.properties` as `${DB_USERNAME}` and `${DB_PASSWORD}`. Do not commit credentials.

Example (Linux/macOS):
```bash
export DB_USERNAME=ticketuser
export DB_PASSWORD=ticketpass
```

Example (Windows PowerShell):
```powershell
$env:DB_USERNAME="ticketuser"
$env:DB_PASSWORD="ticketpass"
```

## Backend Startup

1. Ensure MySQL is running and the `ticket_booking_db` database exists
2. Set `DB_USERNAME` and `DB_PASSWORD` environment variables
3. Build and run:

```bash
cd backend
mvn spring-boot:run
```

Backend: http://localhost:8080

## Frontend Startup

```bash
cd frontend
npm install
npm run dev
```

Frontend: http://localhost:5173

## API Documentation

Base URL: `http://localhost:8080/api`

### GET /api/shows

List all available shows.

**Response:**
```json
[
  {
    "id": 1,
    "title": "Interstellar: IMAX Re-Release",
    "venue": "Chennai IMAX Theatre",
    "showTime": "2026-12-04T19:30:00",
    "ticketPrice": "450.00"
  }
]
```

### GET /api/shows/{showId}/seats

Get seats for a show. Optional `userName` query parameter to mark seats locked by the current user.

**Response:**
```json
[
  {
    "id": 1,
    "seatNumber": "A1",
    "status": "AVAILABLE",
    "lockedByCurrentUser": false
  }
]
```

### POST /api/bookings/lock

Lock seats temporarily.

**Request:**
```json
{
  "showId": 1,
  "seatIds": [1, 2],
  "userName": "User_482"
}
```

**Response:**
```json
{
  "lockedSeatIds": [1, 2],
  "seatNumbers": ["A1", "A2"],
  "lockExpiresAt": "2026-11-27T10:03:00"
}
```

**Error Responses:**
- 400: Validation failure (empty seatIds, duplicates, missing fields)
- 404: Show or seats not found
- 409: Seat already locked or booked, or optimistic locking conflict

### POST /api/bookings/confirm

Confirm a booking for locked seats.

**Request:**
```json
{
  "showId": 1,
  "seatIds": [1, 2],
  "userName": "User_482"
}
```

**Response:**
```json
{
  "bookingReference": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "userName": "User_482",
  "showId": 1,
  "seatNumbers": ["A1", "A2"],
  "totalAmount": "900.00",
  "status": "CONFIRMED",
  "createdAt": "2026-11-27T10:00:00"
}
```

**Error Responses:**
- 409: Lock expired, wrong user, seat not locked, or optimistic locking conflict

## Optimistic Locking

The `Seat` entity uses JPA `@Version` for optimistic locking. When a seat is locked or confirmed, its version is incremented. If two users attempt to lock the same seat concurrently:

1. Both read the seat with version `N`
2. User A's transaction commits first, incrementing version to `N+1`
3. User B's transaction attempts to commit with version `N`, which no longer matches
4. Hibernate throws `OptimisticLockingFailureException`
5. The `GlobalExceptionHandler` returns HTTP 409

Seat IDs are sorted consistently before processing to reduce deadlock risk. All-or-nothing behavior is maintained for multi-seat requests via `@Transactional`.

## Transaction Management

- `@Transactional` is used on `BookingService.lockSeats()` and `BookingService.confirmBooking()`
- `readOnly = true` is used for read-only operations (`getSeatsForShow`)
- All-or-nothing behavior: if any seat in a multi-seat request cannot be locked/confirmed, the entire transaction rolls back
- `spring.jpa.open-in-view=false` prevents lazy loading issues outside transactions

## Expired Lock Cleanup

- `SeatLockCleanupService` is scheduled with `@Scheduled(fixedDelay = 30000)` (every 30 seconds)
- Releases `LOCKED` seats older than 3 minutes (180 seconds)
- Uses a conditional JPQL bulk update: only seats with `status = 'LOCKED'` AND `lockedAt < expiryTime` are updated
- The version is explicitly incremented in the bulk update (`version = version + 1`) because bulk updates bypass normal JPA version checks
- Never overwrites a concurrently booked or re-locked seat (the `status = 'LOCKED'` condition ensures this)

## Testing Instructions

### Backend

```bash
cd backend
mvn clean verify
```

Tests include:
- Successful locking, already locked, already booked, missing seats, wrong show, duplicate seat IDs
- Successful confirmation, wrong user confirmation, expired lock confirmation
- Mixed-seat transaction rollback, correct total calculation, UUID generation
- Expired lock cleanup, validation, optimistic locking conflicts
- Database persistence, unique constraints, foreign keys, version increments
- Real MySQL concurrency: two users attempting to reserve the same seat result in exactly one successful reservation and one conflict

### Frontend

```bash
cd frontend
npm run test
```

Tests include:
- Seat selection and deselection
- Locked and booked seats
- Countdown behavior (start, stop, reset, expiry)
- Polling behavior

### Two-User Concurrency Testing

Run `mvn verify` on the backend. The `BookingIntegrationTest.concurrentLockSameSeat_oneSuccessOneConflict` test launches two threads that attempt to lock the same seat simultaneously. Exactly one succeeds and the other receives an HTTP 409 conflict, with no partial bookings.

## Known Limitations

1. **Username is a demo identity**: The `userName` field is passed by the frontend and is not secure authentication. In production, this would be replaced with proper authentication and authorization.
2. **No payment gateway**: The system generates booking references but does not process payments.
3. **No Redis/Kafka/external distributed locks**: Concurrency is handled entirely via JPA optimistic locking on MySQL.
4. **H2 tests alone are insufficient**: Real MySQL integration tests are required to verify concurrency behavior under actual database isolation levels.
5. **No Docker**: The application is configured to run directly with Java and MySQL.
6. **No screenshots available**: Screenshots section is reserved for future addition.

## GitHub Repository

https://github.com/adhithyaaa2424/Event-Ticket-Booking-Engine.git

## License

MIT
