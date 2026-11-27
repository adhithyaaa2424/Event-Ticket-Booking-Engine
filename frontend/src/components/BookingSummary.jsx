export function BookingSummary({ selectedSeats, ticketPrice, onLock, onConfirm, lockCountdown, isLocked, isConfirming }) {
  const seatCount = selectedSeats.length;
  const total = seatCount > 0 ? (parseFloat(ticketPrice || 0) * seatCount).toFixed(2) : '0.00';

  return (
    <div className="cards p-6 rounded-xl border border-muted-border">
      <h2 className="text-lg font-semibold text-primary-text mb-4">Booking Summary</h2>
      <div className="space-y-4">
        <div className="flex justify-between">
          <span className="text-secondary-text">Selected Seats</span>
          <span className="text-primary-text font-mono">{seatCount}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-secondary-text">Ticket Price</span>
          <span className="text-primary-text font-mono">$ {parseFloat(ticketPrice || 0).toFixed(2)}</span>
        </div>
        <div className="flex justify-between text-lg font-bold">
          <span className="text-primary-text">Total</span>
          <span className="text-primary-text font-mono">$ {total}</span>
        </div>
      </div>

      {isLocked && lockCountdown && lockCountdown.active ? (
        <div className="pt-4 border-t border-muted-border">
          <div className="flex items-center justify-between mb-2">
            <span className="text-secondary-text text-sm">Time Remaining</span>
            <span className="text-primary font-mono">{lockCountdown.display}</span>
          </div>
          <div className="w-full bg-muted-border h-1.5 rounded-full overflow-hidden">
            <div
              className="bg-primary h-full rounded-full transition-all"
              style={{ width: `${(lockCountdown.timeLeft / 180) * 100}%` }}
            />
          </div>
        </div>
      ) : null}

      <div className="mt-6 flex flex-col sm:flex-row gap-3">
        {isLocked && selectedSeats.length > 0 && !lockCountdown.expired ? (
          <button
            onClick={onConfirm}
            disabled={isConfirming}
            className="flex-1 bg-primary hover:bg-primary-hover disabled:opacity-50 text-white font-semibold py-3 rounded-lg transition-colors"
          >
            {isConfirming ? 'Confirming...' : 'Confirm Booking'}
          </button>
        ) : (
          selectedSeats.length > 0 && !isLocked ? (
            <button
              onClick={onLock}
              className="flex-1 bg-primary hover:bg-primary-hover text-white font-semibold py-3 rounded-lg transition-colors"
            >
              Lock Seats
            </button>
          ) : (
            <button disabled className="flex-1 bg-muted-border text-secondary-text font-semibold py-3 rounded-lg">
              Lock Seats
            </button>
          )
        )}
      </div>
    </div>
  );
}
