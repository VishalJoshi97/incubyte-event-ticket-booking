import { ArrowDownRight, CalendarDays, Sparkles } from 'lucide-react';

export default function Hero() {
    function explore() {
        document.getElementById('events')?.scrollIntoView({ behavior: 'smooth' });
    }

    return <section className="hero">
        <div className="hero-orb orb-one"/><div className="hero-orb orb-two"/>
        <div className="hero-content">
            <div className="eyebrow"><span className="eyebrow-dot"/> THE GOOD STUFF HAPPENS TOGETHER</div>
            <h1>Your next story<br/>starts <em>here.</em></h1>
            <p>Big nights, new ideas, and the people you haven't met yet.<br className="desktop-break"/> Find something worth showing up for.</p>
            <button className="hero-cta" onClick={explore}>Find your thing <ArrowDownRight size={17}/></button>
            <div className="hero-note"><span className="note-stars">✳ ✳ ✳</span> Little moments. Big memories.</div>
        </div>
        <div className="hero-art">
            <div className="hero-photo photo-back"><div className="photo-glow"/><div className="photo-person person-one"/><div className="photo-person person-two"/><div className="photo-lights"/></div>
            <div className="hero-photo photo-front"><div className="front-sun"/><div className="front-waves"/><div className="front-caption">GOOD THINGS<br/>ARE HAPPENING <Sparkles size={16}/></div></div>
            <div className="float-sticker sticker-date"><CalendarDays size={15}/><span>THIS<br/><b>WEEK</b></span></div>
            <div className="float-sticker sticker-live"><span className="live-dot"/> LIVE YOUR<br/>BEST NIGHT</div>
            <div className="art-spark spark-a">✳</div><div className="art-spark spark-b">✦</div>
        </div>
        <div className="hero-bottom"><span>CURATED FOR YOUR CURIOSITY</span><span className="scroll-cue">SCROLL TO EXPLORE <ArrowDownRight size={14}/></span></div>
    </section>;
}
