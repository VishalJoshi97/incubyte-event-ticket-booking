# VYBE Backend

The backend is a Java 21 / Spring Boot REST API backed by MySQL. It provides authentication, event management, ticket booking, and booking cancellation.

## Requirements

- Java 21
- MySQL 8 (or a compatible MySQL server)
- Maven Wrapper (`./mvnw` is included)

## Database setup

Create a database and application user in MySQL:

```sql
CREATE DATABASE event_ticket_booking CHARACTER SET utf8mb4;
CREATE USER 'ticket_app'@'localhost' IDENTIFIED BY '<choose-a-local-database-password>';
GRANT ALL PRIVILEGES ON event_ticket_booking.* TO 'ticket_app'@'localhost';
```

## Configure and run

From `backend/`, set the development profile and required environment variables:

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

The default server port is `8080`. The API base URL is `http://localhost:8080/api/v1`. The dev profile uses MySQL configuration and seeds an admin account on startup when the configured username and email are not already present. To reset an existing admin password, update it through a deliberate account-management operation; changing environment variables alone will not overwrite the stored account.

Keep database credentials, JWT signing keys, and admin passwords in local environment variables or a secrets manager. Do not commit them.

## API routes

| Method | Route | Authorization |
| --- | --- | --- |
| POST | `/api/v1/auth/register` | Public |
| POST | `/api/v1/auth/login` | Public |
| GET | `/api/v1/events` | Authenticated |
| GET | `/api/v1/events/search` | Authenticated |
| GET | `/api/v1/events/{id}` | Authenticated |
| POST | `/api/v1/events` | `ROLE_ADMIN` |
| PUT | `/api/v1/events/{id}` | `ROLE_ADMIN` |
| DELETE | `/api/v1/events/{id}` | `ROLE_ADMIN` |
| POST | `/api/v1/events/{id}/book` | Authenticated |
| POST | `/api/v1/events/{id}/add-seats` | `ROLE_ADMIN` |
| GET | `/api/v1/bookings/me` | Authenticated |
| POST | `/api/v1/bookings/{id}/cancel` | Authenticated booking owner |

Login returns a JWT. Send it as `Authorization: Bearer <token>` to protected endpoints. Event search accepts optional name, venue, category, date range (`from` / `to`), and price range (`minPrice` / `maxPrice`) parameters.

## Booking and event rules

- Event codes are unique, and event creation/update requires a future date and time.
- Ticket prices may be zero for free events; total seats must be at least one.
- Booking quantity must be a whole number of at least one and cannot exceed available seats.
- Started events cannot be booked. A successful booking stores the ticket price snapshot and calculated total.
- Only the booking owner may cancel, and only before the event starts. A cancellation returns the reserved seats and cannot be repeated.
- Admin event operations are guarded by Spring Security role authorization.

## Build and tests

```bash
./mvnw compile
./mvnw test
```

## Screenshot placeholder

<!-- Screenshot placeholder: add an API or database setup screenshot here if useful. -->

`screenshots/backend-api.png`
