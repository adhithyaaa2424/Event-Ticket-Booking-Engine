import { useState } from 'react';
import { Copy } from 'lucide-react';

export function BookingModal({ booking, isOpen, onClose }) {
  const [copied, setCopied] = useState(false);

  if (!isOpen || !booking) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center">
      <div className="fixed inset-0 background/80 backdrop-blur-sm" onClick={onClose} />
      <div className="cards p-6 rounded-xl border border-muted-border w-full max-w-md z-10">
        <div className="flex items-center gap-2 mb-4">
          <div className="w-3 h-3 rounded-full bg-primary" />
          <h2 className="text-lg font-bold text-primary-text">Booking Confirmed</h2>
        </div>

        <div className="space-y-4">
          <div className="flex justify-between">
            <span className="text-secondary-text">Booking Reference</span>
            <div className="flex items-center gap-2">
              <span className="text-primary font-mono text-sm break-all">{booking.bookingReference}</span>
              <button
                onClick={() => {
                  navigator.clipboard.writeText(booking.bookingReference);
                  setCopied(true);
                  setTimeout(() => setCopied(false), 2000);
                }}
                className="text-highlights hover:text-primary-text transition-colors"
              >
                <Copy size={16} />
              </button>
            </div>
          </div>
          {copied && <span className="text-primary text-sm">Copied!</span>}
          <div className="flex justify-between">
            <span className="text-secondary-text">Show</span>
            <span className="text-primary-text">{booking.showTitle}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-secondary-text">Venue</span>
            <span className="text-primary-text">{booking.venue}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-secondary-text">Seats</span>
            <span className="text-primary-text">{booking.seatNumbers}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-secondary-text">Amount</span>
            <span className="text-primary-text">$ {parseFloat(booking.totalAmount).toFixed(2)}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-secondary-text">Status</span>
            <span className={`text-primary font-semibold capitalize`}>{booking.status}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-secondary-text">Booked At</span>
            <span className="text-primary-text">{booking.createdAt}</span>
          </div>
        </div>

        <button
          onClick={onClose}
          className="mt-6 w-full bg-primary hover:bg-primary-hover text-white font-semibold py-3 rounded-lg transition-colors"
        >
          Done
        </button>
      </div>
    </div>
  );
}
