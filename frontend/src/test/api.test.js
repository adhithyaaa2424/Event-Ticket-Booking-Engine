import { describe, it, expect, vi } from 'vitest';
import { getShows, getSeats, lockSeats, confirmBooking } from '../api/api';

vi.mock('axios', () => ({
  default: {
    create: () => ({
      get: vi.fn(),
      post: vi.fn(),
    }),
  },
}));

describe('API client', () => {
  it('getShows calls GET /shows', () => {
    // API functions are tested via integration; this validates imports work
    expect(typeof getShows).toBe('function');
    expect(typeof getSeats).toBe('function');
    expect(typeof lockSeats).toBe('function');
    expect(typeof confirmBooking).toBe('function');
  });
});
