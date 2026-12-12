import { Check, X } from 'lucide-react';

export default function Toast({ notice, error, onDismiss }) {
    const message = error || notice;
    if (!message) return null;
    return <div className={error ? 'toast toast-error' : 'toast'} role={error ? 'alert' : 'status'}>
        <span className="toast-icon">{error ? <X size={17}/> : <Check size={17}/>}</span>
        {message}
        <button aria-label="Dismiss notification" onClick={onDismiss}><X size={16}/></button>
    </div>;
}
