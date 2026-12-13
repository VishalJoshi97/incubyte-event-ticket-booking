import { useState } from 'react';
import { ArrowRight, CalendarPlus, Check, MapPin, Minus, Plus } from 'lucide-react';
import { dateParts, googleCalendarUrl, mapsDirectionsUrl, money } from '../../utils/eventUtils';

export default function BookingForm({ event, onSubmit, busy, onClose, success = false, bookedTickets = 1 }) {
    const [tickets, setTickets] = useState(1);
    const date = dateParts(event.eventDate);
    const seats = Math.max(0, Number(event.availableSeats) || 0);
    const validQuantity = Number.isInteger(tickets) && tickets >= 1 && tickets <= seats;
    const unitPrice = Number(event.ticketPrice);
    const total = unitPrice * tickets;
    const isFree = unitPrice === 0;
    const directionsUrl = mapsDirectionsUrl(event.venue);
    const calendarUrl = googleCalendarUrl(event);

    if (success) {
        return <div className="booking-success" aria-live="polite">
            <div className="success-mark"><Check size={22}/></div>
            <div className="modal-eyebrow">BOOKING CONFIRMED</div>
            <h2>You're on<br/><em>the list.</em></h2>
            <p className="modal-subtitle">Your {bookedTickets === 1 ? 'ticket is' : 'tickets are'} booked for {event.name}.</p>
            <div className="booking-preview success-preview">
                <div>{calendarUrl
                    ? <a className="calendar-link booking-calendar-date" href={calendarUrl} target="_blank" rel="noopener noreferrer" title="Add to Google Calendar" aria-label={`Add ${event.name} to Google Calendar`}><CalendarPlus size={13}/><span>{date.weekday} · {date.month} {date.day} · {date.time}</span></a>
                    : <span>{date.weekday} · {date.month} {date.day} · {date.time}</span>}<b>{event.name}</b><a className="venue-link" href={directionsUrl} target="_blank" rel="noopener noreferrer" aria-label={`Get directions to ${event.venue} in Google Maps`}><MapPin size={13}/>{event.venue}</a></div>
                <strong>{bookedTickets} {bookedTickets === 1 ? 'ticket' : 'tickets'}</strong>
            </div>
            <button className="form-submit" onClick={onClose}>Done <ArrowRight size={16}/></button>
        </div>;
    }

    return <>
        <div className="modal-eyebrow">TICKETS FOR A GOOD NIGHT</div>
        <h2>Make a<br/><em>plan.</em></h2>
        <div className="booking-preview">
            <div>{calendarUrl
                ? <a className="calendar-link booking-calendar-date" href={calendarUrl} target="_blank" rel="noopener noreferrer" title="Add to Google Calendar" aria-label={`Add ${event.name} to Google Calendar`}><CalendarPlus size={13}/><span>{date.weekday} · {date.month} {date.day} · {date.time}</span></a>
                : <span>{date.weekday} · {date.month} {date.day} · {date.time}</span>}<b>{event.name}</b><a className="venue-link" href={directionsUrl} target="_blank" rel="noopener noreferrer" aria-label={`Get directions to ${event.venue} in Google Maps`}><MapPin size={13}/>{event.venue}</a></div>
            <strong>{isFree ? 'Free' : money(unitPrice)}<small> / ticket</small></strong>
        </div>
        <div className="booking-availability"><span className="availability-dot" aria-hidden="true"/>{seats} {seats === 1 ? 'seat' : 'seats'} available</div>
        <div className="ticket-picker">
            <div><b id="ticket-quantity-label">Tickets</b><span>Choose how many to reserve</span></div>
            <div className="stepper" role="group" aria-labelledby="ticket-quantity-label">
                <button type="button" aria-label="Remove one ticket" disabled={tickets <= 1 || busy} onClick={() => setTickets(value => value - 1)}><Minus size={15}/></button>
                <output aria-live="polite">{tickets}</output>
                <button type="button" aria-label="Add one ticket" disabled={tickets >= seats || busy} onClick={() => setTickets(value => value + 1)}><Plus size={15}/></button>
            </div>
        </div>
        <div className="booking-summary" aria-live="polite"><span>{tickets} × {isFree ? 'Free' : `${money(unitPrice)} per ticket`}</span><b>{isFree ? 'Free' : money(total)}</b></div>
        <button disabled={busy || !validQuantity} className="form-submit" onClick={() => onSubmit(tickets)}>
            {busy ? 'Reserving tickets…' : 'Confirm booking'} <ArrowRight size={16}/>
        </button>
        <p className="fine-print">No payment is collected here.</p>
    </>;
}
