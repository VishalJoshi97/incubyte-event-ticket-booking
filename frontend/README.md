# GeistManch frontend

React single page app for the Event Ticket Booking System. It uses Vite, Tailwind CSS, and the Spring Boot API in `../backend`.

## Run locally

1. Start the backend on `http://localhost:8080` (its API base is `/api/v1`).
2. From this directory, run `npm install` and `npm run dev`. Node.js 20.19+ or 22.12+ is required by the current Vite version.
3. Open the local URL printed by Vite (normally `http://localhost:5173`).

To configure the API URL, copy `.env.example` to `.env.local`, edit `VITE_API_URL` if needed, and restart Vite. The API host must allow the frontend origin through CORS. `.env.local` is ignored by Git.

## Features

- Register and sign in with token-based authentication.
- Browse upcoming events and filter by name, venue, category, date, and price.
- Keep saved events and filter preferences separate per signed-in user in this browser.
- Book tickets and review or cancel bookings while the event is still upcoming.
- Admin event creation, editing, deletion, and seat additions.

Run `npm run build` to produce the static production site in `dist/`.
