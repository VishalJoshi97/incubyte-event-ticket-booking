import { ArrowRight, LogOut, Menu, Plus, Ticket } from 'lucide-react';

export default function Header({ page, setPage, user, isAdmin, onCreateEvent, onLogin, onRegister, onLogout, onMyTickets }) {
    return <header className="topbar">
        <a className="brand" href="#home" onClick={event => { event.preventDefault(); setPage('discover'); }}>
            <span className="brand-mark"><Ticket size={17} strokeWidth={2.4}/></span>gather<span className="brand-period">.</span>
        </a>
        <nav className="main-nav">
            <button className={page === 'discover' ? 'nav-link active' : 'nav-link'} onClick={() => setPage('discover')}>Discover</button>
            <button className={page === 'bookings' ? 'nav-link active' : 'nav-link'} onClick={onMyTickets}>My tickets</button>
        </nav>
        <div className="top-actions">
            {isAdmin && <button className="admin-create" onClick={onCreateEvent}><Plus size={16}/> Create event</button>}
            {user ? <><button className="avatar" title={user.username}>{(user.username || 'G').slice(0, 1).toUpperCase()}</button>
                <button className="icon-button logout" title="Sign out" onClick={onLogout}><LogOut size={17}/></button></> : <>
                <button className="signin" onClick={onLogin}>Log in</button>
                <button className="signup" onClick={onRegister}>Get started <ArrowRight size={15}/></button>
            </>}
        </div>
        <button className="mobile-menu" aria-label="Switch page" onClick={onMyTickets}><Menu/></button>
    </header>;
}
