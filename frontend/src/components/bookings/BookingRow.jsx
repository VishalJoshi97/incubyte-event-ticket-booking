import { Ticket } from 'lucide-react';
import { dateParts, isPast, money } from '../../utils/eventUtils';

export default function BookingRow({
    booking: b, event, onCancel, busy
}) {
    const d = dateParts(event?.eventDate || b.bookedAt)
    const cancellable = b.status === 'CONFIRMED' && event && !isPast(event)
    return <article className="booking-row">
        <div className="booking-date"><b>{d.day}</b><span>{d.month}</span></div>
        <div className="booking-info"><span className="booking-code">{b.eventCode} <span className="meta-dot"/> BOOKING #{b.id}</span>
            <h3>{b.eventName}</h3><p><Ticket size={14}/>{b.tickets} {b.tickets === 1 ? 'ticket' : 'tickets'} <span
                className="meta-dot"/> Booked {d.weekday}, {d.month} {d.day}</p></div>
        <div className="booking-total"><span>TOTAL PAID</span><b>{money(b.totalPrice)}</b></div>
        <div className="booking-state"><span
            className={b.status === 'CONFIRMED' ? 'status confirmed' : 'status cancelled'}><i/>{b.status.toLowerCase()}</span>{cancellable &&
            <button disabled={busy} onClick={() => onCancel(b)}>Cancel booking</button>}</div>
    </article>
}
