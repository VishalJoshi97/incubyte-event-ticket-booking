import { X } from 'lucide-react';

export default function Modal({
    children, onClose
}) {
    return <div className="modal-backdrop" onMouseDown={e => e.target === e.currentTarget && onClose()}>
        <section className="modal-card">
            <button className="modal-close" onClick={onClose}><X size={19}/></button>
            {children}</section>
    </div>
}
