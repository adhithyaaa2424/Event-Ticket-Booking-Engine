import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, fireEvent, cleanup } from '@testing-library/react';
import { SeatGrid } from '../components/SeatGrid';

vi.mock('../api/api', () => ({}), { virtual: true });

const mockSeats = [
  { id: 1, seatNumber: 'A1', status: 'AVAILABLE', lockedByCurrentUser: false },
  { id: 2, seatNumber: 'A2', status: 'AVAILABLE', lockedByCurrentUser: false },
  { id: 3, seatNumber: 'A3', status: 'LOCKED', lockedByCurrentUser: true },
  { id: 4, seatNumber: 'A4', status: 'LOCKED', lockedByCurrentUser: false },
  { id: 5, seatNumber: 'A5', status: 'BOOKED', lockedByCurrentUser: false },
];

describe('SeatGrid', () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });

  afterEach(() => {
    cleanup();
    vi.useRealTimers();
  });

  it('renders available seats as selectable', () => {
    const onToggleSeat = vi.fn();
    render(
      <SeatGrid
        seats={mockSeats}
        selectedSeatIds={[]}
        userName="user1"
        onToggleSeat={onToggleSeat}
        lockedSeatIds={[]}
      />
    );
    const a1 = screen.getByTestId('seat-1');
    expect(a1).toBeInTheDocument();
    expect(a1).not.toBeDisabled();
  });

  it('renders booked seats as disabled', () => {
    const onToggleSeat = vi.fn();
    render(
      <SeatGrid
        seats={mockSeats}
        selectedSeatIds={[]}
        userName="user1"
        onToggleSeat={onToggleSeat}
        lockedSeatIds={[]}
      />
    );
    const a5 = screen.getByTestId('seat-5');
    expect(a5).toBeDisabled();
  });

  it('renders locked seats by other users as disabled', () => {
    const onToggleSeat = vi.fn();
    render(
      <SeatGrid
        seats={mockSeats}
        selectedSeatIds={[]}
        userName="user1"
        onToggleSeat={onToggleSeat}
        lockedSeatIds={[]}
      />
    );
    const a4 = screen.getByTestId('seat-4');
    expect(a4).toBeDisabled();
  });

  it('toggles seat selection', () => {
    const onToggleSeat = vi.fn();
    render(
      <SeatGrid
        seats={mockSeats}
        selectedSeatIds={[]}
        userName="user1"
        onToggleSeat={onToggleSeat}
        lockedSeatIds={[]}
      />
    );
    const a1 = screen.getByTestId('seat-1');
    fireEvent.click(a1);
    expect(onToggleSeat).toHaveBeenCalledWith(1);
  });

  it('shows selected seats with selected class', () => {
    const onToggleSeat = vi.fn();
    render(
      <SeatGrid
        seats={mockSeats}
        selectedSeatIds={[1]}
        userName="user1"
        onToggleSeat={onToggleSeat}
        lockedSeatIds={[1]}
      />
    );
    const a1 = screen.getByTestId('seat-1');
    expect(a1.className).toContain('selected');
  });
});
