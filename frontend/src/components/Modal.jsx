export default function Modal({ title, onClose, children }) {
  return (
    <div className="modal-bg" onMouseDown={onClose}>
      <div className="modal" onMouseDown={(e) => e.stopPropagation()}>
        <div className="modal-head">
          <h3>{title}</h3>
          <button className="btn ghost" onClick={onClose} aria-label="Fermer">&times;</button>
        </div>
        {children}
      </div>
    </div>
  )
}
