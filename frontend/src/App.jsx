import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { request } from './api/api';
import { categories } from './constants/eventConstants';
import { isPast } from './utils/eventUtils';

import Header from './components/layout/Header';
import Footer from './components/layout/Footer';
import Modal from './components/layout/Modal';
import Toast from './components/layout/Toast';
import Hero from './components/events/Hero';
import EventsSection from './components/events/EventsSection';
import BookingsPage from './components/bookings/BookingsPage';
import AuthForm from './components/forms/AuthForm';
import BookingForm from './components/forms/BookingForm';
import EventForm from './components/forms/EventForm';
import SeatsForm from './components/forms/SeatsForm';

function readStoredUser() {
    try {
        return JSON.parse(localStorage.getItem('gather-user'));
    } catch {
        return null;
    }
}

function favoritesStorageKey(user) {
    const identity = user?.id != null
        ? `user-${user.id}`
        : user?.email
            ? `email-${user.email.trim().toLowerCase()}`
            : 'guest';
    return `gather-favorites:${identity}`;
}

function eventFiltersStorageKey(user) {
    const identity = user?.id != null
        ? `user-${user.id}`
        : user?.email
            ? `email-${user.email.trim().toLowerCase()}`
            : 'guest';
    return `vybe-event-filters:${identity}`;
}

function readStoredFilters(user) {
    const defaults = {
        category: categories[0], query: '', minPrice: '', maxPrice: '',
        fromDate: '', toDate: '', favoritesOnly: false,
    };
    try {
        const stored = JSON.parse(localStorage.getItem(eventFiltersStorageKey(user)) || '{}');
        return {
            category: categories.includes(stored.category) ? stored.category : defaults.category,
            query: typeof stored.query === 'string' ? stored.query : defaults.query,
            minPrice: typeof stored.minPrice === 'string' ? stored.minPrice : defaults.minPrice,
            maxPrice: typeof stored.maxPrice === 'string' ? stored.maxPrice : defaults.maxPrice,
            fromDate: typeof stored.fromDate === 'string' ? stored.fromDate : defaults.fromDate,
            toDate: typeof stored.toDate === 'string' ? stored.toDate : defaults.toDate,
            favoritesOnly: stored.favoritesOnly === true,
        };
    } catch {
        return defaults;
    }
}

function readStoredFavorites(user) {
    try {
        const key = favoritesStorageKey(user);
        let stored = localStorage.getItem(key);
        const legacy = localStorage.getItem('gather-favorites');
        if (stored === null && legacy !== null) {
            stored = legacy;
            localStorage.setItem(key, legacy);
            localStorage.removeItem('gather-favorites');
        }

        const savedIds = JSON.parse(stored || '[]');
        return Array.isArray(savedIds) ? savedIds : [];
    } catch {
        return [];
    }
}

//make default as dark
export default function App() {
    const [theme, setTheme] = useState(() => {
        try {
            return localStorage.getItem('vybe-theme') === 'light' ? 'light' : 'dark';
        } catch {
            return 'dark';
        }
    });
    const [user, setUser] = useState(readStoredUser);
    const [token, setToken] = useState(() => localStorage.getItem('gather-token'));
    const [initialFilters] = useState(() => readStoredFilters(user));
    const [events, setEvents] = useState([]);
    const [favoriteEvents, setFavoriteEvents] = useState([]);
    const [bookings, setBookings] = useState([]);
    const [bookingEvents, setBookingEvents] = useState([]);
    const [page, setPage] = useState('discover');
    const [category, setCategory] = useState(initialFilters.category);
    const [query, setQuery] = useState(initialFilters.query);
    const [filters, setFilters] = useState(false);
    const [modal, setModal] = useState(null);
    const [notice, setNotice] = useState('');
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(false);
    const [minPrice, setMinPrice] = useState(initialFilters.minPrice);
    const [maxPrice, setMaxPrice] = useState(initialFilters.maxPrice);
    const [fromDate, setFromDate] = useState(initialFilters.fromDate);
    const [toDate, setToDate] = useState(initialFilters.toDate);
    const [favoriteIds, setFavoriteIds] = useState(() => readStoredFavorites(user));
    const [favoritesOnly, setFavoritesOnly] = useState(initialFilters.favoritesOnly);
    const bookingInFlight = useRef(false);

    useEffect(() => {
        document.documentElement.dataset.theme = theme;
        document.documentElement.style.colorScheme = theme;
        try {
            localStorage.setItem('vybe-theme', theme);
        } catch {
            // Keep theme switching available if browser storage is disabled.
        }
    }, [theme]);

    useEffect(() => {
        try {
            localStorage.setItem(eventFiltersStorageKey(user), JSON.stringify({
                category, query, minPrice, maxPrice, fromDate, toDate, favoritesOnly,
            }));
        } catch {
            // Keep filtering available when browser storage is disabled.
        }
    }, [user, category, query, minPrice, maxPrice, fromDate, toDate, favoritesOnly]);

    const loadEvents = useCallback(async () => {
        if (!token) {
            setEvents([]);
            return;
        }
        try {
            const data = await request('/events', { token });
            setEvents(Array.isArray(data) ? data : []);
        } catch (requestError) {
            setError(requestError.message);
        }
    }, [token]);

    const loadBookings = useCallback(async () => {
        if (!token) return;
        try {
            const data = await request('/bookings/me', { token });
            const loadedBookings = Array.isArray(data) ? data : [];
            setBookings(loadedBookings);
            const eventIds = [...new Set(loadedBookings.map(booking => booking.eventId).filter(Boolean))];
            const loadedEvents = await Promise.all(eventIds.map(id => request(`/events/${id}`, { token }).catch(() => null)));
            setBookingEvents(loadedEvents.filter(Boolean));
        } catch (requestError) {
            setError(requestError.message);
        }
    }, [token]);

    useEffect(() => { loadEvents(); }, [loadEvents]);

    const loadFavoriteEvents = useCallback(async () => {
        if (!token || favoriteIds.length === 0) return;
        const knownIds = new Set([...events, ...favoriteEvents].map(event => String(event.id)));
        const missingIds = favoriteIds.filter(id => !knownIds.has(String(id)));
        if (missingIds.length === 0) return;

        const fetchedEvents = await Promise.all(missingIds.map(id =>
            request(`/events/${id}`, { token }).catch(() => null),
        ));
        const foundEvents = fetchedEvents.filter(Boolean);
        if (foundEvents.length > 0) {
            setFavoriteEvents(current => {
                const byId = new Map(current.map(event => [String(event.id), event]));
                foundEvents.forEach(event => byId.set(String(event.id), event));
                return [...byId.values()];
            });
        }
    }, [token, favoriteIds, events, favoriteEvents]);

    useEffect(() => { loadFavoriteEvents(); }, [loadFavoriteEvents]);

    useEffect(() => {
        if (page === 'bookings') loadBookings();
    }, [page, loadBookings]);

    useEffect(() => {
        if (!notice && !error) return undefined;
        const timeoutId = window.setTimeout(() => {
            setNotice('');
            setError('');
        }, 4200);
        return () => window.clearTimeout(timeoutId);
    }, [notice, error]);

    const eventList = favoritesOnly
        ? [...events, ...favoriteEvents.filter(saved => !events.some(event => String(event.id) === String(saved.id)))]
        : events;

    const visibleEvents = useMemo(() => eventList.filter(event => {
        const searchableText = `${event.name} ${event.venue} ${event.eventCode}`.toLowerCase();
        const matchesText = searchableText.includes(query.toLowerCase());
        const matchesCategory = category === 'ALL' || event.category === category;
        const price = Number(event.ticketPrice);
        const eventDay = event.eventDate?.slice(0, 10);

        const isFavorite = favoriteIds.some(id => String(id) === String(event.id));

        return matchesText && matchesCategory && (!favoritesOnly || isFavorite)
            && (!minPrice || price >= Number(minPrice))
            && (!maxPrice || price <= Number(maxPrice))
            && (!fromDate || eventDay >= fromDate)
            && (!toDate || eventDay <= toDate);
    }), [eventList, query, category, minPrice, maxPrice, fromDate, toDate, favoriteIds, favoritesOnly]);

    async function authenticate(values, mode) {
        setBusy(true);
        setError('');
        try {
            if (mode === 'register') {
                await request('/auth/register', {
                    method: 'POST',
                    body: JSON.stringify({ username: values.username, email: values.email, password: values.password }),
                });
            }

            const result = await request('/auth/login', {
                method: 'POST',
                body: JSON.stringify({ email: values.email, password: values.password }),
            });

            setToken(result.token);
            setUser(result);
            setFavoriteIds(readStoredFavorites(result));
            setFavoriteEvents([]);
            const savedFilters = readStoredFilters(result);
            setCategory(savedFilters.category);
            setQuery(savedFilters.query);
            setMinPrice(savedFilters.minPrice);
            setMaxPrice(savedFilters.maxPrice);
            setFromDate(savedFilters.fromDate);
            setToDate(savedFilters.toDate);
            setFavoritesOnly(savedFilters.favoritesOnly);
            localStorage.setItem('gather-token', result.token);
            localStorage.setItem('gather-user', JSON.stringify(result));
            setModal(null);
            setNotice(mode === 'register' ? 'Your account is ready. Welcome to GeistManch!' : `Welcome back, ${result.username}.`);
        } catch (requestError) {
            const invalidLogin = mode === 'login' && [401, 500].includes(requestError.status);
            setError(invalidLogin ? 'Enter valid password.' : requestError.message);
        } finally {
            setBusy(false);
        }
    }

    function logout() {
        localStorage.removeItem('gather-token');
        localStorage.removeItem('gather-user');
        setToken(null);
        setUser(null);
        setFavoriteIds(readStoredFavorites(null));
        setFavoriteEvents([]);
        const guestFilters = readStoredFilters(null);
        setCategory(guestFilters.category);
        setQuery(guestFilters.query);
        setMinPrice(guestFilters.minPrice);
        setMaxPrice(guestFilters.maxPrice);
        setFromDate(guestFilters.fromDate);
        setToDate(guestFilters.toDate);
        setFavoritesOnly(guestFilters.favoritesOnly);
        setBookings([]);
        setBookingEvents([]);
        setPage('discover');
        setNotice('You have signed out.');
    }

    async function book(event, tickets) {
        if (!token || bookingInFlight.current) {
            if (!token) {
            setModal({ type: 'auth', mode: 'login' });
            }
            return;
        }
        bookingInFlight.current = true;
        setBusy(true);
        try {
            await request(`/events/${event.id}/book`, {
                method: 'POST', token, body: JSON.stringify({ tickets }),
            });
            setModal(current => current?.type === 'book'
                ? { ...current, success: true, bookedTickets: tickets }
                : current);
            await loadEvents();
        } catch (requestError) {
            setError(requestError.message);
        } finally {
            bookingInFlight.current = false;
            setBusy(false);
        }
    }

    async function cancelBooking(booking) {
        setBusy(true);
        try {
            await request(`/bookings/${booking.id}/cancel`, { method: 'POST', token });
            setNotice('Booking cancelled and seats returned.');
            await Promise.all([loadBookings(), loadEvents()]);
            return true;
        } catch (requestError) {
            setError(requestError.message);
            return false;
        } finally {
            setBusy(false);
        }
    }

    async function adminAction(path, method, body, successMessage) {
        if (!token || user?.role !== 'ROLE_ADMIN') {
            setError('Administrator access is required for this action.');
            return;
        }
        setBusy(true);
        try {
            await request(path, { method, token, body: body ? JSON.stringify(body) : undefined });
            setModal(null);
            setNotice(successMessage);
            await loadEvents();
        } catch (requestError) {
            setError(requestError.message);
        } finally {
            setBusy(false);
        }
    }

    function handleEventAdminAction(action, event) {
        if (user?.role !== 'ROLE_ADMIN') {
            setError('Administrator access is required for this action.');
            return;
        }
        if (action === 'edit') setModal({ type: 'event', event });
        if (action === 'seats') setModal({ type: 'seats', event });
        if (action === 'delete') {
            setModal({ type: 'delete-event', event });
        }
    }

    function resetSearch() {
        setCategory(categories[0]);
        setQuery('');
        setMinPrice('');
        setMaxPrice('');
        setFromDate('');
        setToDate('');
        setFavoritesOnly(false);
    }

    function toggleFavorite(event) {
        const alreadySaved = favoriteIds.some(id => String(id) === String(event.id));
        const nextFavorites = alreadySaved
            ? favoriteIds.filter(id => String(id) !== String(event.id))
            : [...favoriteIds, event.id];
        localStorage.setItem(favoritesStorageKey(user), JSON.stringify(nextFavorites));
        setFavoriteIds(nextFavorites);
        setNotice(alreadySaved ? 'Removed from your saved events.' : 'Added to your saved events.');
    }

    const isAdmin = user?.role === 'ROLE_ADMIN';
    const openLogin = () => setModal({ type: 'auth', mode: 'login' });
    const openRegister = () => setModal({ type: 'auth', mode: 'register' });
    const openMyTickets = () => token ? setPage('bookings') : openLogin();

    return (
        <div className="app-shell">
            <Header
                theme={theme}
                onToggleTheme={() => setTheme(current => current === 'dark' ? 'light' : 'dark')}
                page={page}
                setPage={setPage}
                user={user}
                isAdmin={isAdmin}
                onCreateEvent={() => setModal({ type: 'event' })}
                onLogin={openLogin}
                onRegister={openRegister}
                onLogout={logout}
                onMyTickets={openMyTickets}
            />

            {page === 'discover' ? <>
                <Hero />
                <EventsSection
                    events={visibleEvents}
                    isAdmin={isAdmin}
                    token={token}
                    favoriteIds={favoriteIds}
                    onToggleFavorite={toggleFavorite}
                    favoritesOnly={favoritesOnly}
                    setFavoritesOnly={setFavoritesOnly}
                    onBook={event => setModal({ type: 'book', event })}
                    onAdmin={handleEventAdminAction}
                    error={error}
                    onClearError={() => setError('')}
                    onResetSearch={resetSearch}
                    onLogin={openLogin}
                    filtersState={{
                        category, setCategory, query, setQuery, filters, setFilters,
                        minPrice, setMinPrice, maxPrice, setMaxPrice,
                        fromDate, setFromDate, toDate, setToDate,
                    }}
                />
            </> : <BookingsPage
                bookings={bookings}
                events={[...events, ...bookingEvents.filter(saved => !events.some(event => String(event.id) === String(saved.id)))]}
                onCancel={cancelBooking}
                busy={busy}
                onDiscover={() => setPage('discover')}
            />}

            <Footer onHome={() => setPage('discover')} />
            <Toast notice={notice} error={error} onDismiss={() => { setNotice(''); setError(''); }} />

            {modal && <Modal onClose={() => { if (!busy) setModal(null); }}>
                <div className="modal-content">
                    {modal.type === 'auth' && <AuthForm
                        mode={modal.mode}
                        setMode={mode => setModal({ ...modal, mode })}
                        onSubmit={authenticate}
                        busy={busy}
                        error={error}
                    />}
                    {modal.type === 'book' && <BookingForm
                        event={modal.event}
                        onSubmit={tickets => book(modal.event, tickets)}
                        busy={busy}
                        success={modal.success}
                        bookedTickets={modal.bookedTickets}
                        onClose={() => setModal(null)}
                    />}
                    {modal.type === 'event' && <EventForm
                        event={modal.event}
                        onSubmit={data => adminAction(
                            modal.event ? `/events/${modal.event.id}` : '/events',
                            modal.event ? 'PUT' : 'POST',
                            data,
                            modal.event ? 'Event updated.' : 'Event created.',
                        )}
                        busy={busy}
                    />}
                    {modal.type === 'seats' && <SeatsForm
                        event={modal.event}
                        onSubmit={seats => adminAction(`/events/${modal.event.id}/add-seats`, 'POST', { seats }, 'More seats added.')}
                        busy={busy}
                    />}
                    {modal.type === 'delete-event' && <div className="delete-event-confirm">
                        <div className="modal-eyebrow"><span className="eyebrow-dot danger-dot"/> ADMIN STUDIO · REMOVE EVENT</div>
                        <h2>Remove this<br/><em>event?</em></h2>
                        <p className="modal-subtitle"><b>{modal.event.name}</b> will be removed from event discovery. This action cannot be undone.</p>
                        <div className="delete-event-actions">
                            <button type="button" className="keep-booking" disabled={busy} onClick={() => setModal(null)}>Keep event</button>
                            <button type="button" className="confirm-cancel" disabled={busy} onClick={() => adminAction(`/events/${modal.event.id}`, 'DELETE', null, 'Event deleted.')}>{busy ? 'Deleting event…' : 'Delete event'}</button>
                        </div>
                    </div>}
                </div>
            </Modal>}
        </div>
    );
}
