import { Ticket } from 'lucide-react';

export default function Footer({ onHome }) {
    return <footer className="footer">
        <a className="brand" href="#home" onClick={event => { event.preventDefault(); onHome(); }}>
            <span className="brand-mark"><Ticket size={16}/></span>GeistManch<span className="brand-period">.</span>
        </a>
        <span>Made for the moments that matter.</span>
        <span>© 2026 GeistManch</span>
    </footer>;
}
