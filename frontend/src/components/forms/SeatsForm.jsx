import { useState } from 'react';
import { ArrowRight, Minus, Plus } from 'lucide-react';

export default function SeatsForm({
    event, onSubmit, busy
}) {
    const [seats, setSeats] = useState(10);
    return <>
        <div className="modal-eyebrow"><span className="eyebrow-dot"/> ADMIN STUDIO</div>
        <h2>Make a little<br/><em>more room.</em></h2><p className="modal-subtitle">Add seats to <b>{event.name}</b>.
        There are currently {event.availableSeats} available.</p>
        <div className="ticket-picker">
            <div><b>Additional seats</b><span>Seats are added to current capacity</span></div>
            <div className="stepper">
                <button disabled={seats <= 1} onClick={() => setSeats(seats - 1)}><Minus size={15}/></button>
                <b>{seats}</b>
                <button onClick={() => setSeats(seats + 1)}><Plus size={15}/></button>
            </div>
        </div>
        <button className="form-submit" disabled={busy}
                onClick={() => onSubmit(seats)}>{busy ? 'Updating...' : 'Add seats'} <ArrowRight size={16}/></button>
    </>
}
