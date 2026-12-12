import { useState } from 'react';
import { ArrowRight, MapPin, Minus, Plus } from 'lucide-react';
import { dateParts, money } from '../../utils/eventUtils';

export default function BookingForm({
    event, onSubmit, busy, onClose
}) {
    const [tickets, setTickets] = useState(1), date = dateParts(event.eventDate),
        seats = Math.max(0, event.availableSeats || 0)
    return <>
        <div className="modal-eyebrow"><span className="eyebrow-dot"/> LET'S MAKE A PLAN</div>
        <h2>You're going<br/><em>somewhere.</em></h2>
        <div className="booking-preview">
            <div><span>{date.month} {date.day} · {date.time}</span><b>{event.name}</b><small><MapPin
                size={13}/>{event.venue}</small></div>
            <strong>{money(event.ticketPrice)}</strong></div>
        <div className="ticket-picker">
            <div><b>How many seats?</b><span>{seats} left in the room</span></div>
            <div className="stepper">
                <button disabled={tickets <= 1} onClick={() => setTickets(tickets - 1)}><Minus size={15}/></button>
                <b>{tickets}</b>
                <button disabled={tickets >= seats} onClick={() => setTickets(tickets + 1)}><Plus size={15}/></button>
            </div>
        </div>
        <div className="booking-summary"><span>Total, all in</span><b>{money(Number(event.ticketPrice) * tickets)}</b>
        </div>
        <button disabled={busy} className="form-submit"
                onClick={() => onSubmit(tickets)}>{busy ? 'Securing your seats...' : 'Book my tickets'} <ArrowRight
            size={16}/></button>
        <p className="fine-print">A good plan is a plan shared. Bring someone along.</p></>
}
