# GeistManch Event Ticket Booking System

GeistManch is a full-stack event discovery and ticket booking application built for the Incubyte Event Ticket Booking System assessment. The application pairs a React single-page frontend with a Spring Boot REST API and a MySQL database.

## Features

- Register and sign in with JWT authentication.
- Discover upcoming concerts, conferences, sports, and theatre events.
- Search and filter events by name, venue, category, date, and ticket price.
- Browse free events and book tickets, including zero-cost tickets.
- Save events and discovery filters per signed-in account in this browser.
- Manage bookings, review booking details, and cancel eligible bookings.
- Admin event creation, editing, deletion, and seat additions.
- Responsive light and dark themes.
- Open venue directions in Google Maps and add event times to Google Calendar.

## Repository layout

```text
event-ticket-system/
├── backend/          Spring Boot API and MySQL persistence
├── frontend/         React, Vite, and Tailwind CSS SPA
├── README.md         Full application guide
├── README-backend.md Backend setup and API reference
└── README-frontend.md Frontend setup and feature guide
```

## Requirements

- Java 21
- MySQL 8 (or a compatible MySQL server)
- Node.js 20.19+ or 22.12+
- npm

## Live frontend

The deployed frontend is available at [https://incubyte-event-ticket-booking-iota.vercel.app/](https://incubyte-event-ticket-booking-iota.vercel.app/).

## Run locally

### 1. Create the MySQL database

Create a database and an application user in MySQL. Keep the password in your local environment or secrets manager; do not commit it.

```sql
CREATE DATABASE event_ticket_booking CHARACTER SET utf8mb4;
CREATE USER 'ticket_app'@'localhost' IDENTIFIED BY '<choose-a-local-database-password>';
GRANT ALL PRIVILEGES ON event_ticket_booking.* TO 'ticket_app'@'localhost';
```

### 2. Configure and start the backend

From `backend/`, set the dev profile and the properties used by `application-dev.properties`:

```bash
export SPRING_PROFILES_ACTIVE=dev
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=event_ticket_booking
export DB_USERNAME=ticket_app
export DB_PASSWORD='<your-local-database-password>'
export JWT_SECRET='<a-long-random-signing-secret>'
export ADMIN_USERNAME=vybeadmin
export ADMIN_EMAIL=admin@example.com
export ADMIN_PASSWORD='<a-strong-admin-password>'

./mvnw spring-boot:run
```

The API listens on `http://localhost:8080` by default, with the API base path `http://localhost:8080/api/v1`. In the `dev` profile, the backend seeds the configured admin account if its username and email do not already exist. Changing the seed variables does not reset an existing account's password.

### 3. Configure and start the frontend

In another terminal, from `frontend/`:

```bash
cp .env.example .env.local
npm install
npm run dev
```

The example API URL is `http://localhost:8080/api/v1`. Update `VITE_API_URL` in `.env.local` if the backend uses another address, then restart Vite. Open the local URL printed by Vite, normally `http://localhost:5173`. The deployed frontend is at [https://incubyte-event-ticket-booking-iota.vercel.app/](https://incubyte-event-ticket-booking-iota.vercel.app/).

See [README-backend.md](README-backend.md) and [README-frontend.md](README-frontend.md) for component-specific details.

## API overview

All endpoints are under `/api/v1`.

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| POST | `/auth/register` | Public | Register a user |
| POST | `/auth/login` | Public | Sign in and receive a JWT |
| GET | `/events` | Authenticated | List upcoming events |
| GET | `/events/search` | Authenticated | Search/filter events |
| GET | `/events/{id}` | Authenticated | Get an event |
| POST | `/events` | Admin | Create an event |
| PUT | `/events/{id}` | Admin | Update an event |
| DELETE | `/events/{id}` | Admin | Delete an event |
| POST | `/events/{id}/book` | Authenticated | Book tickets |
| POST | `/events/{id}/add-seats` | Admin | Add event seats |
| GET | `/bookings/me` | Authenticated | List the current user's bookings |
| POST | `/bookings/{id}/cancel` | Authenticated owner | Cancel an eligible booking |

## Business rules

- Event codes are unique.
- Events must be scheduled in the future; zero-price events are allowed.
- A booking requires at least one whole ticket and cannot exceed available seats.
- Successful bookings store the ticket count, unit price, total price, booking time, and status.
- Started events cannot be booked.
- Only the booking owner can cancel, only before the event starts, and a booking cannot be cancelled twice. Cancellation returns the seats.
- Admin-only event operations are protected by backend role authorization.

## Verification

Run the backend test suite from `backend/` with `./mvnw test`. Build the frontend from `frontend/` with `npm run build`. A frontend test script is not currently configured.

## Screenshots

### Home page

![GeistManch home page](screenshots/home_page.png)

### Home page — dark theme

![GeistManch home page in dark theme](screenshots/home_page-dark.png)

### Event filters

![GeistManch event filters](screenshots/filters.png)

### Free events

![GeistManch free events](screenshots/free_events.png)

### Login

![GeistManch login](screenshots/login.png)

### Create account

![GeistManch create account](screenshots/create_account.png)

### Create event

![GeistManch admin create event](screenshots/create_event.png)

### Book tickets

![GeistManch booking flow](screenshots/book_ticket.png)

### My tickets

![GeistManch My Tickets page](screenshots/my_tickets.png)

## My AI Usage

OpenAI Codex was used as an AI coding assistant during implementation. It helped inspect the existing code, iterate on the React interface, diagnose frontend and backend error handling, add client and server validation, and prepare documentation. Changes were checked with frontend production builds, backend compilation, and browser inspection for selected UI behavior. AI suggestions were reviewed against the existing API and business rules; the developer remains responsible for reviewing and explaining the submitted code.

AI assistance accelerated implementation and debugging, especially when working across the React and Spring Boot layers. Browser and build checks were still necessary to catch mismatches between source code and the running application.
