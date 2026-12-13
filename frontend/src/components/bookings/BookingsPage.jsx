import { useState } from 'react';
import { ArrowRight, CalendarDays, TicketCheck } from 'lucide-react';
import { isPast, money } from '../../utils/eventUtils';
import BookingRow from './BookingRow';
import Modal from '../layout/Modal';

const bookingTabs = [
    { id: 'upcoming', label: 'Upcoming' },
    { id: 'completed', label: 'Completed' },
    { id: 'cancelled', label: 'Cancelled' },
];

export default function BookingsPage({ bookings, events, onCancel, busy, onDiscover }) {
    const [selectedTab, setSelectedTab] = useState('upcoming');
    const [cancelTarget, setCancelTarget] = useState(null);
    const eventFor = booking => events.find(event => String(event.id) === String(booking.eventId));

    const upcoming = bookings.filter(booking => {
        if (booking.status !== 'CONFIRMED') return false;
        const event = eventFor(booking);
        return !event || !isPast(event);
    });
    const completed = bookings.filter(booking => booking.status === 'CONFIRMED'
        && eventFor(booking) && isPast(eventFor(booking)));
    const cancelled = bookings.filter(booking => booking.status === 'CANCELLED');
    const groups = { upcoming, completed, cancelled };
    const selectedBookings = groups[selectedTab];
    const confirmCancellation = async () => {
        if (!cancelTarget || busy) return;
        const cancelledSuccessfully = await onCancel(cancelTarget);
        if (cancelledSuccessfully) setCancelTarget(null);
    };

    return <main className="bookings-page">
        <div className="section-kicker">YOUR GEISTMANCH ACCOUNT</div>
        <div className="bookings-title-row">
            <div><h1>My tickets<span className="title-period">.</span></h1><p>Every plan, ticket and change in one place.</p></div>
            <div className="booking-ticket-count"><TicketCheck size={20}/><b>{upcoming.length.toString().padStart(2, '0')}</b><span>UPCOMING<br/>PLANS</span></div>
        </div>

        <div className="booking-tabs" role="group" aria-label="Filter bookings by status">
            {bookingTabs.map(tab => <button key={tab.id} className={selectedTab === tab.id ? 'booking-tab active' : 'booking-tab'}
                aria-pressed={selectedTab === tab.id} onClick={() => setSelectedTab(tab.id)}>
                {tab.label}<span>{groups[tab.id].length}</span>
            </button>)}
        </div>

        <section className="booking-panel" aria-live="polite" aria-label={`${bookingTabs.find(tab => tab.id === selectedTab)?.label} bookings`}>
            {selectedBookings.length ? <div className="booking-list">
                {selectedBookings.map(booking => {
                    const event = eventFor(booking);
                    const canCancel = selectedTab === 'upcoming' && Boolean(event) && !isPast(event);
                    return <BookingRow key={booking.id} booking={booking} event={event} statusLabel={selectedTab}
                        canCancel={canCancel} onRequestCancel={setCancelTarget} busy={busy}/>;
                })}
            </div> : <div className="empty-state bookings-empty">
                <div className="empty-icon"><CalendarDays size={21}/></div>
                <h2>{selectedTab === 'upcoming' ? 'Nothing booked yet.' : `No ${selectedTab} bookings.`}</h2>
                <p>{selectedTab === 'upcoming' ? 'Find an event and make a plan worth keeping.' : 'Your booking history will appear here.'}</p>
                <button onClick={onDiscover}>Explore events <ArrowRight size={15}/></button>
            </div>}
        </section>

        {cancelTarget && <Modal label="Confirm booking cancellation" onClose={() => !busy && setCancelTarget(null)}>
            <div className="modal-content cancel-confirm">
                <div className="modal-eyebrow">CHANGE OF PLANS</div>
                <h2>Cancel this<br/><em>booking?</em></h2>
                <p className="modal-subtitle">Your {cancelTarget.tickets === 1 ? 'ticket' : `${cancelTarget.tickets} tickets`} for <b>{cancelTarget.eventName}</b> will be released. This action can’t be undone.</p>
                <div className="cancel-booking-ref"><span>BOOKING #{cancelTarget.id}</span><b>{money(cancelTarget.totalPrice)}</b></div>
                <div className="cancel-actions">
                    <button className="keep-booking" disabled={busy} onClick={() => setCancelTarget(null)}>Keep booking</button>
                    <button className="confirm-cancel" disabled={busy} onClick={confirmCancellation}>{busy ? 'Cancelling…' : 'Confirm cancellation'}</button>
                </div>
            </div>
        </Modal>}
    </main>;
}
