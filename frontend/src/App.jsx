import { useState, useEffect, useCallback, useRef } from 'react';
import { getShows, getSeats, lockSeats, confirmBooking } from './api/api';
import { Header } from './components/Header';
import { ShowSelector } from './components/ShowSelector';
import { SeatGrid } from './components/SeatGrid';
import { SeatLegend } from './components/SeatLegend';
import { BookingSummary } from './components/BookingSummary';
import { BookingModal } from './components/BookingModal';
import { Toast } from './components/Toast';
import { LoadingSpinner } from './components/LoadingSpinner';
import { useSeatPolling } from './hooks/useSeatPolling';
import { useCountdown } from './hooks/useCountdown';
import { X, RefreshCw } from 'lucide-react';

const USER_NAME = 'User_' + Math.floor(Math.random() * 1000).toString().padStart(3, '0');

export default function App() {
  const [shows, setShows] = useState([]);
  const [selectedShowId, setSelectedShowId] = useState(null);
  const [seats, setSeats] = useState([]);
  const [selectedSeatIds, setSelectedSeatIds] = useState([]);
  const [ticketPrice, setTicketPrice] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const [isLocking, setIsLocking] = useState(false);
  const [isConfirming, setIsConfirming] = useState(false);
  const [booking, setBooking] = useState(null);
  const [isBookingModalOpen, setIsBookingModalOpen] = useState(false);
  const [toast, setToast] = useState(null);

  const countdown = useCountdown(() => {
    setSelectedSeatIds([]);
    setToast({
      message: 'Lock expired. Seats released. Refreshing availability...',
      type: 'error',
    });
  });

  const { pollingError } = useSeatPolling(
    selectedShowId,
    USER_NAME,
    seats,
    (nextSeats) => {
      setSeats(nextSeats);
      const availableIds = new Set(nextSeats.filter((s) => s.status === 'AVAILABLE').map((s) => s.id));
      setSelectedSeatIds((prev) => prev.filter((id) => availableIds.has(id)));
    }
  );

  useEffect(() => {
    setIsLoading(true);
    getShows()
      .then((response) => {
        const data = response.data || [];
        setShows(data);
        if (data.length > 0) {
          setSelectedShowId(data[0].id);
          loadSeats(data[0].id);
        }
      })
      .catch((err) => {
        setToast({ message: 'Failed to load shows', type: 'error' });
      })
      .finally(() => setIsLoading(false));
  }, []);

  const loadSeats = useCallback((showId) => {
    setIsLoading(true);
    getSeats(showId, USER_NAME)
      .then((response) => {
        const data = response.data || [];
        setSeats(data);
        const show = shows.find((s) => s.id === showId);
        if (show) setTicketPrice(show.ticketPrice);
        setSelectedSeatIds([]);
      })
      .catch((err) => {
        setToast({ message: 'Failed to load seats', type: 'error' });
      })
      .finally(() => setIsLoading(false));
  }, [shows]);

  useEffect(() => {
    if (selectedShowId) loadSeats(selectedShowId);
  }, [selectedShowId, loadSeats]);

  const showToast = (message, type) => {
    setToast({ message, type });
    setTimeout(() => setToast(null), 5000);
  };

  const handleSelectSeat = (seatId) => {
    const seat = seats.find((s) => s.id === seatId);
    if (!seat) return;

    if (seat.status === 'BOOKED') return;
    if (seat.status === 'LOCKED' && !seat.lockedByCurrentUser) return;

    setSelectedSeatIds((prev) => {
      if (prev.includes(seatId)) {
        return prev.filter((id) => id !== seatId);
      }
      return [...prev, seatId];
    });
  };

  const handleLockSeats = async () => {
    if (selectedSeatIds.length === 0) return;
    if (!selectedShowId) return;

    setIsLocking(true);
    try {
      const response = await lockSeats(selectedShowId, selectedSeatIds, USER_NAME);
      const data = response.data;
      countdown.start();
      setToast({
        message: `${data.seatNumbers.join(', ')} locked successfully`,
        type: 'success',
      });
    } catch (err) {
      if (err.response && err.response.status === 409) {
        setToast({ message: 'Some seats are no longer available. Refreshing...', type: 'error' });
        loadSeats(selectedShowId);
      } else {
        setToast({ message: err.response?.data?.message || 'Failed to lock seats', type: 'error' });
      }
    } finally {
      setIsLocking(false);
    }
  };

  const handleConfirmBooking = async () => {
    if (selectedSeatIds.length === 0) return;
    if (!selectedShowId) return;

    setIsConfirming(true);
    try {
      const response = await confirmBooking(selectedShowId, selectedSeatIds, USER_NAME);
      const data = response.data;
      setBooking({
        bookingReference: data.bookingReference,
        showTitle: shows.find((s) => s.id === data.showId)?.title || 'Unknown',
        venue: '',
        seatNumbers: data.seatNumbers.join(', '),
        totalAmount: data.totalAmount,
        status: data.status,
        createdAt: data.createdAt,
      });
      countdown.stop();
      setSelectedSeatIds([]);
      setIsBookingModalOpen(true);
      setToast({ message: 'Booking confirmed!', type: 'success' });
    } catch (err) {
      if (err.response && err.response.status === 409) {
        setToast({ message: 'Lock expired or conflict. Refreshing...', type: 'error' });
        loadSeats(selectedShowId);
      } else {
        setToast({ message: err.response?.data?.message || 'Failed to confirm booking', type: 'error' });
      }
    } finally {
      setIsConfirming(false);
    }
  };

  const handleCloseModal = () => {
    setIsBookingModalOpen(false);
    setBooking(null);
  };

  const show = shows.find((s) => s.id === selectedShowId);

  return (
    <div className="min-h-screen background">
      <Header />

      <div className="max-w-6xl mx-auto px-4 py-6">
        {isLoading && (
          <div className="flex flex-col items-center justify-center py-20">
            <LoadingSpinner />
          </div>
        )}

        {!isLoading && shows.length > 0 && (
          <div className="space-y-6">
            <ShowSelector onShowSelect={setSelectedShowId} />

            <div className="flex flex-col lg:flex-row gap-6">
              <div className="lg:w-3/4 space-y-6">
                <div className="flex items-center justify-between">
                  <h2 className="text-xl font-bold text-primary-text">
                    Seats for {show?.title || ''}
                  </h2>
                  <SeatLegend />
                </div>

                <SeatGrid
                  seats={seats}
                  selectedSeatIds={selectedSeatIds}
                  userName={USER_NAME}
                  onToggleSeat={handleSelectSeat}
                  lockedSeatIds={seats
                    .filter((s) => s.status === 'LOCKED' && s.lockedByCurrentUser)
                    .map((s) => s.id)}
                />

                {pollingError && (
                  <div className="p-3 bg-primary/10 border border-primary/20 text-primary rounded text-sm">
                    {pollingError}
                  </div>
                )}
              </div>

              <div className="lg:w-1/4">
                <BookingSummary
                  selectedSeats={selectedSeatIds}
                  ticketPrice={ticketPrice}
                  onLock={handleLockSeats}
                  onConfirm={handleConfirmBooking}
                  lockCountdown={countdown}
                  isLocked={countdown.active}
                  isConfirming={isConfirming}
                />
              </div>
            </div>
          </div>
        )}

        <BookingModal
          booking={booking}
          isOpen={isBookingModalOpen}
          onClose={handleCloseModal}
        />

        {toast && <Toast message={toast.message} type={toast.type} onClose={() => setToast(null)} />}
      </div>
    </div>
  );
}
