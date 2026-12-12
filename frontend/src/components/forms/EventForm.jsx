import { ArrowRight } from 'lucide-react';
import { categories } from '../../constants/eventConstants';

export default function EventForm({
    event, onSubmit, busy
}) {
    const initial = event ? {
        eventCode: event.eventCode,
        name: event.name,
        venue: event.venue,
        category: event.category,
        eventDate: event.eventDate?.slice(0, 16),
        ticketPrice: event.ticketPrice,
        totalSeats: event.totalSeats
    } : {category: 'CONCERT'}
    return <>
        <div className="modal-eyebrow"><span className="eyebrow-dot"/> ADMIN STUDIO</div>
        <h2>{event ? <>Shape the<br/><em>details.</em></> : <>Make it<br/><em>happen.</em></>}</h2>
        <form className="stack-form event-form" onSubmit={e => {
            e.preventDefault();
            const values = Object.fromEntries(new FormData(e.currentTarget));
            values.ticketPrice = Number(values.ticketPrice);
            values.totalSeats = Number(values.totalSeats);
            onSubmit(values)
        }}>{[['Event code', 'eventCode', 'text'], ['Event name', 'name', 'text'], ['Venue', 'venue', 'text']].map(([label, name, type]) =>
            <label key={name}>{label}<input name={name} required defaultValue={initial[name]}/></label>)}
            <div className="form-two"><label>Category<select name="category"
                                                             defaultValue={initial.category}>{categories.slice(1).map(c =>
                <option key={c} value={c}>{c.charAt(0) + c.slice(1).toLowerCase()}</option>)}</select></label><label>Starts
                at<input name="eventDate" type="datetime-local" required defaultValue={initial.eventDate}/></label>
            </div>
            <div className="form-two"><label>Ticket price<input name="ticketPrice" type="number" min="0.01" step="0.01"
                                                                required
                                                                defaultValue={initial.ticketPrice}/></label><label>Total
                seats<input name="totalSeats" type="number" min="1" required defaultValue={initial.totalSeats}/></label>
            </div>
            <button className="form-submit"
                    disabled={busy}>{busy ? 'Saving...' : event ? 'Save changes' : 'Create event'} <ArrowRight
                size={16}/></button>
        </form>
    </>
}
