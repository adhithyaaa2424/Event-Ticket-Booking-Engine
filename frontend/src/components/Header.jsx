export function Header() {
  return (
    <header className="flex items-center justify-between px-6 py-4 background border-b border-muted-border">
      <div className="flex items-center gap-3">
        <div className="w-3 h-3 rounded-full bg-primary" />
        <h1 className="text-xl font-bold text-primary-text tracking-tight">
          Ticket<span className="text-primary">Booking</span>
        </h1>
      </div>
      <div className="text-secondary-text text-sm">
        Event Ticket Booking Engine
      </div>
    </header>
  );
}
