# GeistManch Frontend

The frontend is a responsive React SPA built with Vite, Tailwind CSS, and Lucide icons. It consumes the Spring Boot API and keeps event, authentication, and booking data in the existing API flow.

## Requirements

- Node.js 20.19+ or 22.12+
- npm
- Backend API available at the configured `VITE_API_URL`

## Live site

Open the deployed frontend: [https://incubyte-event-ticket-booking-iota.vercel.app/](https://incubyte-event-ticket-booking-iota.vercel.app/).

## Setup and run

```bash
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

The default API URL in `.env.example` is `http://localhost:8080/api/v1`. Change `VITE_API_URL` in `.env.local` to match your backend and restart Vite. The development URL is normally `http://localhost:5173`.

Create a production bundle with:

```bash
npm run build
```

Vite writes the bundle to `frontend/dist/`.

## Main functionality

- Registration and login with JWT authentication.
- Upcoming event discovery with text, category, price, and date filters.
- A dedicated Free Events section for API events with a ticket price of zero.
- Event cards show event status, venue, availability, and price; venue and date links open Maps and Google Calendar.
- Booking quantity selection and booking confirmation.
- My Tickets views for upcoming, completed, and cancelled bookings, with permitted cancellation.
- Admin event creation, editing, deletion, and seat management.
- Per-user saved events and filter preferences stored in browser storage.
- Persistent light/dark theme toggle on desktop and mobile.

The frontend does not supply mock event data. A signed-in user needs a working backend connection to load events and bookings. Admin actions are additionally authorized by the backend; hiding controls in the UI is not the security boundary.

## Screenshots

![GeistManch home page](screenshots/home_page.png)

![GeistManch home page in dark theme](screenshots/home_page-dark.png)

![GeistManch event filters](screenshots/filters.png)

![GeistManch free events](screenshots/free_events.png)

![GeistManch login](screenshots/login.png)

![GeistManch create account](screenshots/create_account.png)

![GeistManch admin create event](screenshots/create_event.png)

![GeistManch booking flow](screenshots/book_ticket.png)

![GeistManch My Tickets page](screenshots/my_tickets.png)
