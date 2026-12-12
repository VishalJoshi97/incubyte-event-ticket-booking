import { ArrowRight, Clock3, Heart, MapPin } from 'lucide-react';
import { art } from '../../constants/eventConstants';
import { dateParts, isPast, money } from '../../utils/eventUtils';

export default function EventCard({event, index, isAdmin, isFavorite, onToggleFavorite, onBook, onAdmin}) {
                        const date = dateParts(event.eventDate), palette = art[event.category] || art.CONCERT, unavailable = event.availableSeats <= 0 || isPast(event)
                        return <article className="event-card" style={{'--card-delay': `${index * 70}ms`}}>
                    <div className="card-art" style={{'--art-bg': palette[0], '--art-light': palette[1]}}>
                        <div className={`art-graphic graphic-${event.category?.toLowerCase() || 'concert'}`}><span
                            className="graphic-sun"/><span className="graphic-ridge ridge-one"/><span
                            className="graphic-ridge ridge-two"/><span className="graphic-line"/></div>
                        <div className="card-date"><b>{date.day}</b><span>{date.month}</span></div>
                        <div className="card-art-word">{palette[2]}<br/><i>after hours</i></div>
                        <span className="art-code">{event.eventCode}</span>
                        <button className={isFavorite ? 'save-button active' : 'save-button'}
                                type="button" title={isFavorite ? 'Remove from saved events' : 'Save event'}
                                aria-label={isFavorite ? `Remove ${event.name} from saved events` : `Save ${event.name}`}
                                aria-pressed={Boolean(isFavorite)} onClick={onToggleFavorite}>
                            <Heart size={16} fill={isFavorite ? 'currentColor' : 'none'}/>
                        </button>
                        <div className="art-grain"/>
                    </div>
                    <div className="card-info">
                        <div className="card-meta"><span>{event.category?.toLowerCase()}</span><span
                            className="meta-dot"/><span>{date.weekday}</span></div>
                        <h3>{event.name}</h3>
                        <div className="event-details"><span><MapPin size={14}/>{event.venue}</span><span><Clock3
                            size={14}/>{date.time}</span></div>
                        <div className="card-footer">
                            <div className="price"><b>{money(event.ticketPrice)}</b><span>/ person</span></div>
                            <button className={unavailable ? 'book-button disabled' : 'book-button'}
                                    disabled={unavailable}
                                    onClick={onBook}>{event.availableSeats <= 0 ? 'Sold out' : isPast(event) ? 'Started' : <>Get
                                tickets <ArrowRight size={15}/></>}</button>
                        </div>
                        {isAdmin && <div className="admin-tools">
                            <button onClick={() => onAdmin('edit', event)}>Edit</button>
                            <button onClick={() => onAdmin('seats', event)}>Add seats</button>
                            <button onClick={() => onAdmin('delete', event)}>Delete</button>
                        </div>}</div>
                </article>
            }
