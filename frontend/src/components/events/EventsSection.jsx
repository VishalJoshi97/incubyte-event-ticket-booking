import { Compass, Search, SlidersHorizontal, ArrowRight, X, ChevronDown, Heart } from 'lucide-react';
import { categories } from '../../constants/eventConstants';
import EventCard from './EventCard';

export default function EventsSection({ events, isAdmin, onBook, onAdmin, error, onClearError, onResetSearch, onLogin, token, filtersState, favoriteIds, onToggleFavorite, favoritesOnly, setFavoritesOnly }) {
    const { category, setCategory, query, setQuery, filters, setFilters, minPrice, setMinPrice,
        maxPrice, setMaxPrice, fromDate, setFromDate, toDate, setToDate } = filtersState;
    const hasActiveFilters = category !== 'ALL' || Boolean(query || minPrice || maxPrice || fromDate || toDate);
    const freeEvents = events.filter(event => Number(event.ticketPrice) === 0);
    const paidEvents = events.filter(event => Number(event.ticketPrice) !== 0);

    return <main id="events" className="events-section">
        <div className="section-heading">
            <div><div className="section-kicker">THE LINEUP</div><h2>Make a little <em>room</em><br className="mobile-only"/> for fun.</h2><p>Good plans are closer than you think.</p></div>
            <div className="event-count"><span>{events.length.toString().padStart(2, '0')}</span><small>MATCHING<br/>EVENTS</small></div>
        </div>
        <div className="toolbar">
            <div className="category-list" role="group" aria-label="Filter events by category">{categories.map(value => <button key={value} onClick={() => setCategory(value)}
                className={category === value ? 'category-pill selected' : 'category-pill'} aria-pressed={category === value}>
                {value === 'ALL' ? 'Everything' : value.charAt(0) + value.slice(1).toLowerCase()}
            </button>)}</div>
            <div className="search-filter">
                <label className="search-box"><Search size={17}/><input aria-label="Search events by name or venue" value={query} onChange={event => setQuery(event.target.value)} placeholder="Search events or venues"/><kbd aria-hidden="true">⌘ K</kbd></label>
                <button className={filters ? 'filter-button open' : 'filter-button'} aria-expanded={filters} aria-controls="advanced-filters" onClick={() => setFilters(!filters)}><SlidersHorizontal size={16}/> Filter <ChevronDown size={14}/></button>
                <button className={favoritesOnly ? 'saved-toggle active' : 'saved-toggle'} aria-pressed={favoritesOnly}
                    onClick={() => setFavoritesOnly(!favoritesOnly)}><Heart size={15} fill={favoritesOnly ? 'currentColor' : 'none'}/>
                    Saved <span>{favoriteIds.length}</span></button>
            </div>
        </div>
        {filters && <div className="filter-panel" id="advanced-filters" role="group" aria-label="Advanced event filters">
            <span className="filter-label">PRICE</span><label>₹ <input aria-label="Minimum ticket price in rupees" type="number" min="0" placeholder="Min" value={minPrice} onChange={event => setMinPrice(event.target.value)}/></label>
            <span>to</span><label>₹ <input aria-label="Maximum ticket price in rupees" type="number" min="0" placeholder="Max" value={maxPrice} onChange={event => setMaxPrice(event.target.value)}/></label>
            <span className="date-filter-label">DATE</span><label className="date-filter">From <input aria-label="Events from date" type="date" value={fromDate} onChange={event => setFromDate(event.target.value)}/></label>
            <label className="date-filter">To <input aria-label="Events through date" type="date" value={toDate} onChange={event => setToDate(event.target.value)}/></label>
            <button className="clear-filters" onClick={onResetSearch}>Clear filters</button>
        </div>}
        {error && <div className="inline-error"><span>{error}</span><button aria-label="Dismiss error" onClick={onClearError}><X size={16}/></button></div>}
        {freeEvents.length > 0 && <section className="free-events-section" aria-labelledby="free-events-heading">
            <div className="free-events-heading"><div><span className="section-kicker">NO TICKET FEE</span>
                <h3 id="free-events-heading">Free events</h3><p>Good plans, at no cost.</p></div>
                <span className="free-events-count">{freeEvents.length.toString().padStart(2, '0')} FREE</span>
            </div>
            <div className="event-grid">{freeEvents.map((event, index) => <EventCard key={event.id} event={event} index={index}
                isAdmin={isAdmin} isFavorite={favoriteIds.some(id => String(id) === String(event.id))}
                onToggleFavorite={() => onToggleFavorite(event)} onBook={() => onBook(event)} onAdmin={action => onAdmin(action, event)}/>)}</div>
        </section>}
        {paidEvents.length > 0 && <>
            {freeEvents.length > 0 && <div className="more-events-heading"><span className="section-kicker">MORE TO EXPLORE</span></div>}
            <div className="event-grid">{paidEvents.map((event, index) => <EventCard key={event.id} event={event} index={index}
                isAdmin={isAdmin} isFavorite={favoriteIds.some(id => String(id) === String(event.id))}
                onToggleFavorite={() => onToggleFavorite(event)} onBook={() => onBook(event)} onAdmin={action => onAdmin(action, event)}/>)}</div>
        </>}
        {events.length === 0 && <div className="empty-state"><div className="empty-icon"><Compass size={26}/></div>
                <h3>{!token ? 'Sign in to see what’s happening.' : favoritesOnly ? favoriteIds.length ? 'No saved events match these filters.' : 'No saved events yet.' : hasActiveFilters ? 'No events match these filters.' : 'No upcoming events right now.'}</h3>
                <p>{!token ? 'Your next great night is just a sign in away.' : favoritesOnly && favoriteIds.length === 0 ? 'Tap the heart on an event to save it here.' : 'Adjust your search or clear the filters to see more events.'}</p>
                {token && hasActiveFilters && <button onClick={onResetSearch}>Clear filters <ArrowRight size={15}/></button>}
                {token && !hasActiveFilters && favoritesOnly && <button onClick={() => setFavoritesOnly(false)}>Show upcoming events <ArrowRight size={15}/></button>}
                {token && !hasActiveFilters && !favoritesOnly && favoriteIds.length > 0 && <button onClick={() => setFavoritesOnly(true)}>View saved events <ArrowRight size={15}/></button>}
                {!token && <button onClick={onLogin}>Log in to explore <ArrowRight size={15}/></button>}
            </div>}
    </main>;
}
