export function SeatLegend() {
  return (
    <div className="flex flex-wrap items-center gap-6 p-4 cards rounded-xl border border-muted-border">
      <div className="flex items-center gap-2">
        <div className="w-6 h-6 rounded-full bg-available" />
        <span className="text-secondary-text text-sm">Available</span>
      </div>
      <div className="flex items-center gap-2">
        <div className="w-6 h-6 rounded-full bg-locked" />
        <span className="text-secondary-text text-sm">Locked</span>
      </div>
      <div className="flex items-center gap-2">
        <div className="w-6 h-6 rounded-full bg-booked" />
        <span className="text-secondary-text text-sm">Booked</span>
      </div>
      <div className="flex items-center gap-2">
        <div className="w-6 h-6 rounded-full bg-primary" />
        <span className="text-secondary-text text-sm">Selected</span>
      </div>
    </div>
  );
}
