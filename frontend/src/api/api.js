import axios from 'axios';

const API_BASE = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const getShows = () => api.get('/shows');

export const getSeats = (showId, userName) =>
  api.get(`/shows/${showId}/seats`, { params: { userName } });

export const lockSeats = (showId, seatIds, userName) =>
  api.post('/bookings/lock', { showId, seatIds, userName });

export const confirmBooking = (showId, seatIds, userName) =>
  api.post('/bookings/confirm', { showId, seatIds, userName });
