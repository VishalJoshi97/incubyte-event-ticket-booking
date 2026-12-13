import { ArrowRight, CalendarPlus, Heart, MapPin } from 'lucide-react';
import { categoryLabels } from '../../constants/eventConstants';
import { dateParts, googleCalendarUrl, isPast, mapsDirectionsUrl, money } from '../../utils/eventUtils';

export default function EventCard({ event, index, isAdmin, isFavorite, onToggleFavorite, onBook, onAdmin }) {
    const date = dateParts(event.eventDate);
    const categoryLabel = categoryLabels[event.category] || 'Event';
    const started = isPast(event);
    const soldOut = Number(event.availableSeats) <= 0;
    const unavailable = soldOut || started;
    const eventStatus = started ? 'Started' : soldOut ? 'Sold out' : 'Upcoming';
    const availability = soldOut ? 'No seats left' : `${event.availableSeats} available`;
    const directionsUrl = mapsDirectionsUrl(event.venue);
    const calendarUrl = googleCalendarUrl(event);
    const isFree = Number(event.ticketPrice) === 0;

    return <article className={`event-card poster-${event.category?.toLowerCase() || 'concert'}`} style={{ '--card-order': index }}>
        <div className="event-poster">
            <div className="poster-topline"><span>GEISTMANCH / {event.eventCode}</span>{calendarUrl
                ? <a className="calendar-link poster-date" href={calendarUrl} target="_blank" rel="noopener noreferrer" title="Add to Google Calendar" aria-label={`Add ${event.name} to Google Calendar`}><CalendarPlus size={12}/>{date.month} {date.day}</a>
                : <span>{date.month} {date.day}</span>}</div>
            <span className="poster-category">{categoryLabel}</span>
            <div className="poster-bottomline"><span>{date.weekday}</span><span>{date.time}</span></div>
            <button className={isFavorite ? 'save-button active' : 'save-button'} type="button"
                title={isFavorite ? 'Remove from saved events' : 'Save event'}
                aria-label={isFavorite ? `Remove ${event.name} from saved events` : `Save ${event.name}`}
                aria-pressed={Boolean(isFavorite)} onClick={onToggleFavorite}>
                <Heart size={17} fill={isFavorite ? 'currentColor' : 'none'}/>
            </button>
        </div>
        <div className="card-info">
            <div className="card-meta"><span>{categoryLabel}</span><span className="meta-dot"/>
                <span className={`event-status ${started ? 'status-started' : soldOut ? 'status-sold-out' : 'status-upcoming'}`}>{eventStatus}</span></div>
            <h3>{event.name}</h3>
            <div className="event-details"><a className="venue-link" href={directionsUrl} target="_blank" rel="noopener noreferrer" aria-label={`Get directions to ${event.venue} in Google Maps`}><MapPin size={14}/>{event.venue}</a>
                <span className={`availability ${soldOut ? 'unavailable' : ''}`}><i aria-hidden="true"/>{availability}</span></div>
            <div className="card-footer">
                <div className={isFree ? 'price price-free' : 'price'}><b>{isFree ? 'Free' : money(event.ticketPrice)}</b><span>{isFree ? 'No fee' : '/ person'}</span></div>
                <button className={unavailable ? 'book-button disabled' : 'book-button'} disabled={unavailable}
                    onClick={onBook}>{soldOut ? 'Sold out' : started ? 'Started' : <>Book tickets <ArrowRight size={15}/></>}</button>
            </div>
            {isAdmin && <div className="admin-tools" aria-label={`Admin actions for ${event.name}`}>
                <button onClick={() => onAdmin('edit', event)}>Edit</button>
                <button onClick={() => onAdmin('seats', event)}>Add seats</button>
                <button onClick={() => onAdmin('delete', event)}>Delete</button>
            </div>}
        </div>
    </article>;
}
