import { useEffect, useRef, useState } from 'react';

export function useCountdown(onExpiry) {
  const [timeLeft, setTimeLeft] = useState(180);
  const [active, setActive] = useState(false);
  const timerRef = useRef(null);

  useEffect(() => {
    return () => {
      if (timerRef.current) clearInterval(timerRef.current);
    };
  }, []);

  const start = () => {
    setTimeLeft(180);
    setActive(true);

    if (timerRef.current) clearInterval(timerRef.current);
    timerRef.current = setInterval(() => {
      setTimeLeft((prev) => {
        const next = Math.max(0, prev - 1);
        if (next <= 0) {
          setActive(false);
          if (timerRef.current) clearInterval(timerRef.current);
          if (onExpiry) onExpiry();
        }
        return next;
      });
    }, 1000);
  };

  const stop = () => {
    setActive(false);
    if (timerRef.current) clearInterval(timerRef.current);
  };

  const reset = () => {
    stop();
    setTimeLeft(180);
  };

  const minutes = Math.floor(timeLeft / 60);
  const seconds = timeLeft % 60;
  const display = `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;

  return { timeLeft, display, active, start, stop, reset, expired: timeLeft <= 0 && active === false };
}
