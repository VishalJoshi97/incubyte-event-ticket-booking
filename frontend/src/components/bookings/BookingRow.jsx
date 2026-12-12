import { CalendarPlus, MapPin, Ticket } from 'lucide-react';
import { dateParts, googleCalendarUrl, mapsDirectionsUrl, money } from '../../utils/eventUtils';

export default function BookingRow({ booking, event, statusLabel, canCancel, onRequestCancel, busy }) {
    const date = dateParts(event?.eventDate || booking.bookedAt);
    const cancelled = booking.status === 'CANCELLED';
    const directionsUrl = mapsDirectionsUrl(event?.venue);
    const calendarUrl = googleCalendarUrl(event);

    return <article className="booking-row">
        {calendarUrl
            ? <a className="booking-date calendar-link" href={calendarUrl} target="_blank" rel="noopener noreferrer" title="Add to Google Calendar" aria-label={`Add ${booking.eventName} to Google Calendar`}><b>{date.day}</b><span>{date.month}</span><CalendarPlus className="calendar-date-icon" size={12}/></a>
            : <div className="booking-date" aria-label={`${date.month} ${date.day}`}><b>{date.day}</b><span>{date.month}</span></div>}
        <div className="booking-info">
            <span className="booking-code">{booking.eventCode}<span className="meta-dot"/> BOOKING #{booking.id}</span>
            <h3>{booking.eventName}</h3>
            <div className="booking-meta">
                {event?.venue && <a className="venue-link" href={directionsUrl} target="_blank" rel="noopener noreferrer" aria-label={`Get directions to ${event.venue} in Google Maps`}><MapPin size={13}/>{event.venue}</a>}
                <span><Ticket size={13}/>{booking.tickets} {booking.tickets === 1 ? 'ticket' : 'tickets'}</span>
            </div>
        </div>
        <div className="booking-total"><span>TOTAL PRICE</span><b>{money(booking.totalPrice)}</b></div>
        <div className="booking-state">
            <span className={`status ${cancelled ? 'cancelled' : statusLabel === 'completed' ? 'completed' : 'confirmed'}`}>
                <i/>{statusLabel}
            </span>
            {canCancel && <button disabled={busy} onClick={() => onRequestCancel(booking)}>Cancel booking</button>}
        </div>
    </article>;
}
