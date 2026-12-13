import { useState } from 'react';
import { ArrowRight, LogOut, Menu, Moon, Plus, Sun, Ticket, X } from 'lucide-react';

export default function Header({ theme, onToggleTheme, page, setPage, user, isAdmin, onCreateEvent, onLogin, onRegister, onLogout, onMyTickets }) {
    const [mobileOpen, setMobileOpen] = useState(false);
    const closeMenu = () => setMobileOpen(false);
    const showTickets = () => { closeMenu(); onMyTickets(); };
    const ThemeIcon = theme === 'dark' ? Sun : Moon;
    const nextTheme = theme === 'dark' ? 'light' : 'dark';

    return <header className="topbar">
        <a className="brand" href="#home" onClick={event => { event.preventDefault(); closeMenu(); setPage('discover'); }}>
            <span className="brand-mark"><Ticket size={16} strokeWidth={1.9}/></span>
            <span>GeistManch<span className="brand-period">.</span></span>
        </a>
        <nav className="main-nav" aria-label="Main navigation">
            <button className={page === 'discover' ? 'nav-link active' : 'nav-link'} aria-current={page === 'discover' ? 'page' : undefined}
                onClick={() => setPage('discover')}>Discover</button>
            <button className={page === 'bookings' ? 'nav-link active' : 'nav-link'} aria-current={page === 'bookings' ? 'page' : undefined}
                onClick={onMyTickets}>My tickets</button>
        </nav>
        <div className="top-actions">
            <button className="theme-toggle" type="button" aria-label={`Switch to ${nextTheme} theme`} aria-pressed={theme === 'dark'} onClick={onToggleTheme}>
                <ThemeIcon size={15}/><span>{nextTheme === 'dark' ? 'Dark' : 'Light'}</span>
            </button>
            {isAdmin && <button className="admin-create" onClick={onCreateEvent}><Plus size={15}/> Create event</button>}
            {user ? <><span className="account-name">{user.username}</span>
                <button className="icon-button logout" aria-label="Sign out" title="Sign out" onClick={onLogout}><LogOut size={16}/></button></> : <>
                <button className="signin" onClick={onLogin}>Log in</button>
                <button className="signup" onClick={onRegister}>Create account <ArrowRight size={14}/></button>
            </>}
        </div>
        <button className="mobile-menu" aria-label={mobileOpen ? 'Close navigation' : 'Open navigation'}
            aria-expanded={mobileOpen} aria-controls="mobile-navigation" onClick={() => setMobileOpen(!mobileOpen)}>
            {mobileOpen ? <X size={20}/> : <Menu size={20}/>}
        </button>
        {mobileOpen && <nav className="mobile-nav" id="mobile-navigation" aria-label="Mobile navigation">
            <button onClick={() => { setPage('discover'); closeMenu(); }}>Discover</button>
            <button onClick={showTickets}>My tickets</button>
            <button className="mobile-theme-toggle" type="button" aria-label={`Switch to ${nextTheme} theme`} aria-pressed={theme === 'dark'} onClick={() => { onToggleTheme(); closeMenu(); }}>
                <ThemeIcon size={16}/><span>Switch to {nextTheme} theme</span>
            </button>
            {isAdmin && <button onClick={() => { onCreateEvent(); closeMenu(); }}>Create event</button>}
            {user ? <button onClick={() => { onLogout(); closeMenu(); }}>Sign out</button> : <>
                <button onClick={() => { onLogin(); closeMenu(); }}>Log in</button>
                <button onClick={() => { onRegister(); closeMenu(); }}>Create account</button>
            </>}
        </nav>}
    </header>;
}
