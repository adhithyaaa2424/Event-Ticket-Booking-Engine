export function Toast({ message, type = 'success', onClose }) {
  if (!message) return null;

  const colors = {
    success: 'bg-primary text-white',
    error: 'bg-primary text-white',
    info: 'bg-primary text-white',
  };

  return (
    <div
      className={`fixed bottom-6 right-6 z-50 p-4 rounded-lg shadow-lg ${colors[type]} flex items-center gap-3 animate-in fade-in slide-in-from-right-2 duration-300`}
    >
      <span className="text-sm">{message}</span>
      <button
        onClick={onClose}
        className="text-white/70 hover:text-white transition-colors"
      >
        ✕
      </button>
    </div>
  );
}
