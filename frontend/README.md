# Gather frontend

React single page app for the Event Ticket Booking System. It uses Vite, Tailwind CSS, and the Spring Boot API in `../backend`.

## Run locally

1. Start the backend on `http://localhost:8080` (its API base is `/api/v1`).
2. From this directory, run `npm install` and `npm run dev`.
3. Open the local URL printed by Vite (normally `http://localhost:5173`).

To use a different backend URL, create `.env.local` with `VITE_API_URL=http://localhost:8080/api/v1` and restart Vite. The API host must allow the frontend origin through CORS.

## Features

- Register and sign in with token-based authentication.
- Browse upcoming events and filter by name, venue, category, date, and price.
- Book tickets and review or cancel bookings while the event is still upcoming.
- Admin event creation, editing, deletion, and seat additions.

Run `npm run build` to produce the static production site in `dist/`.
