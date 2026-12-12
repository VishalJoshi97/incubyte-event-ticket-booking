import { ArrowRight, CalendarDays, MapPin, Ticket } from 'lucide-react';
import { categories } from '../../constants/eventConstants';

export default function EventForm({ event, onSubmit, busy }) {
    const initial = event ? {
        eventCode: event.eventCode,
        name: event.name,
        venue: event.venue,
        category: event.category,
        eventDate: event.eventDate?.slice(0, 16),
        ticketPrice: event.ticketPrice,
        totalSeats: event.totalSeats,
    } : { category: 'CONCERT' };

    function submit(eventObject) {
        eventObject.preventDefault();
        const values = Object.fromEntries(new FormData(eventObject.currentTarget));
        values.ticketPrice = Number(values.ticketPrice);
        values.totalSeats = Number(values.totalSeats);
        onSubmit(values);
    }

    return <>
        <div className="modal-eyebrow"><span className="eyebrow-dot"/> ADMIN STUDIO · EVENT DETAILS</div>
        <h2>{event ? <>Shape the<br/><em>details.</em></> : <>Make it<br/><em>happen.</em></>}</h2>
        <p className="modal-subtitle">Fields marked <span className="required-mark">*</span> are required.</p>
        <form className="stack-form event-form" onSubmit={submit}>
            <div className="admin-form-section"><span className="admin-form-heading">THE EVENT</span>
                <label>Event name <span className="required-mark">*</span><input name="name" required maxLength="160" defaultValue={initial.name} placeholder="e.g. An evening of live music" autoComplete="off"/></label>
                <div className="form-two">
                    <label>Event code <span className="required-mark">*</span><input name="eventCode" required maxLength="40" defaultValue={initial.eventCode} placeholder="e.g. EVT-2027" autoComplete="off"/></label>
                    <label>Category <span className="required-mark">*</span><select name="category" required defaultValue={initial.category}>{categories.slice(1).map(category =>
                        <option key={category} value={category}>{category.charAt(0) + category.slice(1).toLowerCase()}</option>)}</select></label>
                </div>
            </div>
            <div className="admin-form-section"><span className="admin-form-heading"><MapPin size={13}/> PLACE & TIME</span>
                <label>Venue <span className="required-mark">*</span><input name="venue" required maxLength="180" defaultValue={initial.venue} placeholder="Venue and city" autoComplete="off"/></label>
                <label>Starts at <span className="required-mark">*</span><span className="admin-input-icon"><CalendarDays size={15}/><input name="eventDate" type="datetime-local" required defaultValue={initial.eventDate}/></span></label>
            </div>
            <div className="admin-form-section"><span className="admin-form-heading"><Ticket size={13}/> TICKETS</span>
                <div className="form-two">
                    <label>Ticket price <span className="required-mark">*</span><span className="admin-input-prefix">₹<input name="ticketPrice" type="number" min="0.01" step="0.01" required defaultValue={initial.ticketPrice} placeholder="0.00" inputMode="decimal"/></span></label>
                    <label>Total seats <span className="required-mark">*</span><input name="totalSeats" type="number" min="1" step="1" required defaultValue={initial.totalSeats} placeholder="e.g. 120" inputMode="numeric"/></label>
                </div>
            </div>
            <button className="form-submit admin-submit" disabled={busy}>{busy ? 'Saving event…' : event ? 'Save changes' : 'Create event'} <ArrowRight size={16}/></button>
        </form>
    </>;
}
