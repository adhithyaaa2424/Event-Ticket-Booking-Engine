import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, cleanup } from '@testing-library/react';
import React from 'react';
import { getSeats } from '../api/api';
import { useSeatPolling } from '../hooks/useSeatPolling';

vi.mock('../api/api', () => ({
  getSeats: vi.fn(),
}), { virtual: true });

function TestComponent({ showId, userName }) {
  const [seats, setSeats] = React.useState([]);
  useSeatPolling(showId, userName, seats, (next) => setSeats(next));
  return <div data-testid="seatCount">{seats.length}</div>;
}

describe('useSeatPolling', () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.clearAllMocks();
  });

  afterEach(() => {
    cleanup();
    vi.useRealTimers();
  });

  it('calls getSeats on mount', async () => {
    getSeats.mockResolvedValue({ data: [{ id: 1, seatNumber: 'A1', status: 'AVAILABLE', lockedByCurrentUser: false }] });

    render(<TestComponent showId={1} userName="user1" />);
    expect(getSeats).toHaveBeenCalledWith(1, 'user1');
  });
});
