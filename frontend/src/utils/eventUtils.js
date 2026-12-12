export function dateParts(value) {
    const date = new Date(value);
    return {
        month: date.toLocaleDateString('en-US', { month: 'short' }).toUpperCase(),
        day: date.toLocaleDateString('en-US', { day: '2-digit' }),
        weekday: date.toLocaleDateString('en-US', { weekday: 'long' }),
        time: date.toLocaleTimeString('en-US', { hour: 'numeric', minute: '2-digit' }),
    };
}

export function money(value) {
    return new Intl.NumberFormat('en-IN', {
        style: 'currency', currency: 'INR', maximumFractionDigits: 0,
    }).format(Number(value || 0));
}

export function isPast(event) {
    return new Date(event.eventDate) <= new Date();
}

export function mapsDirectionsUrl(destination) {
    const location = String(destination || '').trim();
    if (!location) return null;
    return `https://www.google.com/maps/dir/?api=1&destination=${encodeURIComponent(location)}`;
}

export function googleCalendarUrl(event) {
    if (!event?.name || !event?.eventDate) return null;

    const rawDate = String(event.eventDate);
    const hasTimeZone = /(?:Z|[+-]\d{2}:?\d{2})$/i.test(rawDate);
    const localDate = rawDate.length === 16 ? `${rawDate}:00` : rawDate;
    const start = new Date(hasTimeZone ? rawDate : `${localDate}+05:30`);
    if (Number.isNaN(start.getTime())) return null;

    // Event records contain a start time only, so use a one-hour calendar slot.
    const end = new Date(start.getTime() + 60 * 60 * 1000);
    const formatGoogleDate = date => date.toISOString().replace(/[-:]/g, '').replace(/\.\d{3}/, '');
    const params = new URLSearchParams({
        action: 'TEMPLATE',
        text: event.name,
        dates: `${formatGoogleDate(start)}/${formatGoogleDate(end)}`,
        stz: 'Asia/Kolkata',
        etz: 'Asia/Kolkata',
        location: event.venue || '',
    });
    return `https://calendar.google.com/calendar/r/eventedit?${params.toString()}`;
}
