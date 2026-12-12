import { useState } from 'react';
import { ArrowRight, Minus, Plus, Ticket } from 'lucide-react';

export default function SeatsForm({ event, onSubmit, busy }) {
    const [seats, setSeats] = useState(10);
    return <>
        <div className="modal-eyebrow"><span className="eyebrow-dot"/> ADMIN STUDIO · CAPACITY</div>
        <h2>Make a little<br/><em>more room.</em></h2>
        <p className="modal-subtitle">Add tickets to <b>{event.name}</b>. Current availability: <b>{event.availableSeats}</b> seats.</p>
        <div className="seat-adjuster">
            <div className="seat-adjuster-title"><span className="admin-form-icon"><Ticket size={16}/></span><div><b>Additional seats</b><span>Increase this event’s total capacity</span></div></div>
            <div className="stepper" role="group" aria-label="Number of seats to add">
                <button type="button" aria-label="Remove one seat" disabled={seats <= 1 || busy} onClick={() => setSeats(value => value - 1)}><Minus size={15}/></button>
                <output aria-live="polite">{seats}</output>
                <button type="button" aria-label="Add one seat" disabled={busy} onClick={() => setSeats(value => value + 1)}><Plus size={15}/></button>
            </div>
        </div>
        <button className="form-submit admin-submit" disabled={busy || seats < 1} onClick={() => onSubmit(seats)}>{busy ? 'Updating capacity…' : `Add ${seats} seats`} <ArrowRight size={16}/></button>
    </>;
}
