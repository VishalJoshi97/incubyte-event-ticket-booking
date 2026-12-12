import { ArrowRight, Ticket, TicketCheck } from 'lucide-react';
import { isPast } from '../../utils/eventUtils';
import BookingRow from './BookingRow';

export default function BookingsPage({bookings, events, onCancel, busy, onDiscover}) {
                    const active = bookings.filter(b => b.status === 'CONFIRMED' && events.some(e => e.id === b.eventId && !isPast(e))), past = bookings.filter(b => !active.includes(b))
                    return <main className="bookings-page"><div className="section-kicker">YOUR LITTLE BLACK BOOK</div><div className="bookings-title-row"><div><h1>Your plans,<br/><em>all in one place.</em></h1><p>Everything you've said yes to.</p></div><div className="booking-ticket-count"><TicketCheck size={22}/>
            <b>{active.length.toString().padStart(2, '0')}</b><span>UPCOMING<br/>PLANS</span></div></div>{!bookings.length ? <div className="empty-state bookings-empty"><div className="empty-icon"><Ticket size={25}/>
</div>
    <h3>Your next good story is out there.</h3>
    <p>Once you book an event, all the details will live right here.</p>
    <button onClick={onDiscover}>Explore events <ArrowRight size={15}/></button>
</div> :
    <><h2 className="booking-list-label">UP NEXT <span>{active.length}</span></h2>
        <div className="booking-list">{active.map(b => <BookingRow key={b.id} booking={b}
                                                                   event={events.find(e => e.id === b.eventId)}
                                                                   onCancel={onCancel} busy={busy}/>)}</div>
        {past.length > 0 && <><h2 className="booking-list-label past-label">THE ARCHIVE <span>{past.length}</span></h2>
            <div className="booking-list archived">{past.map(b => <BookingRow key={b.id} booking={b}
                                                                              event={events.find(e => e.id === b.eventId)}
                                                                              onCancel={onCancel} busy={busy}/>)}</div>
        </>}</>
}</main>
}
