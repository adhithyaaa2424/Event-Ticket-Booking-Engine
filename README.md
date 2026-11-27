# Concurrent Event Ticket Booking Engine

A high-concurrency event ticket booking engine built with Spring Boot 3.5.x, Java 25, MySQL 8, and React 18+ with Vite and Tailwind CSS.

## Repository
https://github.com/adhithyaaa2424/Event-Ticket-Booking-Engine.git

## Technology Stack

### Backend
- Java 25
- Spring Boot 3.5.x
- Spring Data JPA
- MySQL 8
- Maven

### Frontend
- React 18+
- Vite
- Tailwind CSS
- Axios
- Lucide React

## Project Structure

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
│       │   │   ├── service/
│       │   │   ├── repository/
│       │   │   ├── entity/
│       │   │   ├── enums/
│       │   │   ├── dto/
│       │   │   ├── exception/
│       │   │   └── seeder/
│       │   └── resources/
│       │       └── application.properties
│       └── test/
│           └── java/com/ticketbooking/
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── tailwind.config.js
    ├── postcss.config.js
    ├── index.html
    └── src/
        ├── api/api.js
        ├── components/
        ├── hooks/
        ├── utils/
        ├── App.jsx
        ├── main.jsx
        └── index.css
```

## Getting Started

### Prerequisites
- Java 25
- Maven 3.x
- MySQL 8.x
- Node.js LTS
- npm

### MySQL Setup
```sql
CREATE DATABASE ticket_booking_db;
```

### Backend Startup
```bash
cd backend
mvn spring-boot:run
```

### Frontend Startup
```bash
cd frontend
npm install
npm run dev
```

### Access
- Backend: http://localhost:8080
- Frontend: http://localhost:5173

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/shows | List all shows |
| GET | /api/shows/{showId}/seats | Get seats for a show |
| POST | /api/bookings/lock | Lock seats |
| POST | /api/bookings/confirm | Confirm booking |

## Concurrency

This application uses optimistic locking (@Version) to ensure only one user can lock a seat at a time. Concurrent lock attempts result in HTTP 409 for the losing request.

## License
MIT