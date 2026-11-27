import { useState } from 'react';
import { X } from 'lucide-react';

const ROWS = ['A', 'B', 'C', 'D', 'E'];
const SEATS_PER_ROW = 8;

export function SeatGrid({
  seats,
  selectedSeatIds,
  userName,
  onSelectSeat,
  onToggleSeat,
  lockedSeatIds,
}) {
  const selectedSet = new Set(selectedSeatIds || []);
  const lockedSet = new Set(lockedSeatIds || []);

  const getSeatClass = (seat) => {
    const isSelected = selectedSet.has(seat.id);
    const isOwnLocked = seat.status === 'LOCKED' && seat.lockedByCurrentUser;

    if (seat.status === 'BOOKED') return 'seat booked';
    if (seat.status === 'LOCKED' && !isOwnLocked) return 'seat locked';
    if (isOwnLocked) return 'seat locked own-locked';
    if (isSelected) return 'seat available selected';
    return 'seat available';
  };

  return (
    <div className="flex flex-col items-center gap-8">
      <div className="w-full max-w-2xl">
        <div className="w-full bg-background border border-muted-border rounded-lg p-2 mb-4 flex justify-center items-center relative">
          <div className="absolute -top-6 left-1/2 -translate-x-1/2 text-secondary-text text-xs uppercase tracking-wider">
            SCREEN
          </div>
          <div className="w-64 h-1 bg-secondary-text/20 rounded-full" />
        </div>
      </div>

      <div className="grid grid-cols-8 gap-2 max-w-2xl w-full">
        {ROWS.flatMap((row) =>
          Array.from({ length: SEATS_PER_ROW }, (_, i) => {
            const seatNumber = row + (i + 1);
            const seat = seats.find((s) => s.seatNumber === seatNumber);
            if (!seat) return null;

            const seatClass = getSeatClass(seat);
            const isDisabled = seat.status === 'BOOKED' || (seat.status === 'LOCKED' && !seat.lockedByCurrentUser);

            return (
              <button
                key={seat.id}
                data-testid={`seat-${seat.id}`}
                onClick={() => onToggleSeat(seat.id)}
                onMouseDown={(e) => e.preventDefault()}
                disabled={isDisabled}
                className={`${seatClass} w-10 h-10 rounded flex items-center justify-center text-xs font-medium transition-all disabled:opacity-50 disabled:cursor-not-allowed`}
              >
                {seat.status === 'BOOKED' ? <X size={12} strokeWidth={2} /> : seatNumber}
              </button>
            );
          })
        )}
      </div>
    </div>
  );
}
