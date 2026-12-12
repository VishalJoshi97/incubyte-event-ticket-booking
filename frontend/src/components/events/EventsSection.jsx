import { Compass, Search, SlidersHorizontal, ArrowRight, X, ChevronDown, Heart } from 'lucide-react';
import { categories } from '../../constants/eventConstants';
import EventCard from './EventCard';

export default function EventsSection({ events, isAdmin, onBook, onAdmin, error, onClearError, onResetSearch, onLogin, token, filtersState, favoriteIds, onToggleFavorite, favoritesOnly, setFavoritesOnly }) {
    const { category, setCategory, query, setQuery, filters, setFilters, minPrice, setMinPrice,
        maxPrice, setMaxPrice, fromDate, setFromDate, toDate, setToDate } = filtersState;

    return <main id="events" className="events-section">
        <div className="section-heading">
            <div><div className="section-kicker">THE LINEUP</div><h2>Make a little <em>room</em><br className="mobile-only"/> for fun.</h2><p>Good plans are closer than you think.</p></div>
            <div className="event-count"><span>{events.length.toString().padStart(2, '0')}</span><small>EVENTS<br/>TO EXPLORE</small></div>
        </div>
        <div className="toolbar">
            <div className="category-list">{categories.map(value => <button key={value} onClick={() => setCategory(value)}
                className={category === value ? 'category-pill selected' : 'category-pill'}>
                {value === 'ALL' ? 'Everything' : value.charAt(0) + value.slice(1).toLowerCase()}
            </button>)}</div>
            <div className="search-filter">
                <label className="search-box"><Search size={17}/><input value={query} onChange={event => setQuery(event.target.value)} placeholder="Find your next thing..."/><kbd>⌘ K</kbd></label>
                <button className={filters ? 'filter-button open' : 'filter-button'} onClick={() => setFilters(!filters)}><SlidersHorizontal size={16}/> Filter <ChevronDown size={14}/></button>
                <button className={favoritesOnly ? 'saved-toggle active' : 'saved-toggle'} aria-pressed={favoritesOnly}
                    onClick={() => setFavoritesOnly(!favoritesOnly)}><Heart size={15} fill={favoritesOnly ? 'currentColor' : 'none'}/>
                    Saved <span>{favoriteIds.length}</span></button>
            </div>
        </div>
        {filters && <div className="filter-panel">
            <span>PRICE</span><label>$ <input type="number" min="0" placeholder="Min" value={minPrice} onChange={event => setMinPrice(event.target.value)}/></label>
            <span>to</span><label>$ <input type="number" min="0" placeholder="Max" value={maxPrice} onChange={event => setMaxPrice(event.target.value)}/></label>
            <span className="date-filter-label">WHEN</span><label className="date-filter">From <input type="date" value={fromDate} onChange={event => setFromDate(event.target.value)}/></label>
            <label className="date-filter">To <input type="date" value={toDate} onChange={event => setToDate(event.target.value)}/></label>
            <button onClick={onResetSearch}>Clear</button>
        </div>}
        {error && <div className="inline-error"><span>{error}</span><button aria-label="Dismiss error" onClick={onClearError}><X size={16}/></button></div>}
        {events.length ? <div className="event-grid">{events.map((event, index) => <EventCard key={event.id} event={event} index={index}
            isAdmin={isAdmin} isFavorite={favoriteIds.some(id => String(id) === String(event.id))}
            onToggleFavorite={() => onToggleFavorite(event)} onBook={() => onBook(event)} onAdmin={action => onAdmin(action, event)}/>)}</div>
            : <div className="empty-state"><div className="empty-icon"><Compass size={26}/></div>
                <h3>{!token ? 'Sign in to see what’s happening.' : favoritesOnly ? 'No saved events yet.' : 'Nothing on this page (yet).'}</h3>
                <p>{!token ? 'Your next great night is just a sign in away.' : favoritesOnly ? 'Tap the heart on an event to save it here.' : 'Try another category or give those filters a little wiggle.'}</p>
                {token ? <button onClick={onResetSearch}>Show me everything <ArrowRight size={15}/></button>
                    : <button onClick={onLogin}>Log in to explore <ArrowRight size={15}/></button>}
            </div>}
    </main>;
}
