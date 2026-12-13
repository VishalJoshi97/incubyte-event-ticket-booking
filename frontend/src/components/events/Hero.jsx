import { ArrowDownRight, ArrowUpRight } from 'lucide-react';

const categories = ['Live music', 'Ideas & conversation', 'Sport & theatre'];

export default function Hero() {
    function explore() {
        document.getElementById('events')?.scrollIntoView({ behavior: 'smooth' });
    }

    return <section className="hero" aria-labelledby="hero-title">
        <div className="hero-copy">
            <div className="eyebrow"><span className="eyebrow-rule"/> A GUIDE TO GOING OUT</div>
            <h1 id="hero-title">Make room for<br/><em>something good.</em></h1>
            <p>Concerts, ideas and nights out worth putting on your calendar.</p>
            <button className="hero-cta" onClick={explore}>Explore events <ArrowDownRight size={17}/></button>
        </div>
        <aside className="hero-index" aria-label="What you can discover">
            <div className="hero-index-heading"><span>THE GEISTMANCH GUIDE</span><ArrowUpRight size={17}/></div>
            <ol>{categories.map((label, index) => <li key={label}><span>0{index + 1}</span><b>{label}</b></li>)}</ol>
            <p>One good plan can change the whole week.</p>
        </aside>
    </section>;
}
