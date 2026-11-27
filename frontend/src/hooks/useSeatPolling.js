import { useEffect, useRef, useState } from 'react';
import { getSeats } from '../api/api';

export function useSeatPolling(showId, userName, seats, onSeatsUpdate) {
  const pollingRef = useRef(false);
  const [pollingError, setPollingError] = useState(null);

  useEffect(() => {
    if (!showId || pollingRef.current) return;

    pollingRef.current = true;

    const poll = async () => {
      try {
        const response = await getSeats(showId, userName);
        const nextSeats = response.data || [];
        onSeatsUpdate(nextSeats);
        setPollingError(null);
      } catch (error) {
        setPollingError(error.message || 'Failed to refresh seat availability');
      }
    };

    poll();
    const interval = setInterval(poll, 4000);

    return () => {
      clearInterval(interval);
      pollingRef.current = false;
    };
  }, [showId, userName, onSeatsUpdate]);

  return { pollingError };
}
