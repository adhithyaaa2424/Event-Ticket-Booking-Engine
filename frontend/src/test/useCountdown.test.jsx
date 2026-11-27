import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, fireEvent, cleanup, act } from '@testing-library/react';
import { useCountdown } from '../hooks/useCountdown';

function TestComponent({ onExpiry }) {
  const { timeLeft, display, active, start, stop, reset, expired } = useCountdown(onExpiry);
  return (
    <div>
      <span data-testid="display">{display}</span>
      <span data-testid="active">{active ? 'true' : 'false'}</span>
      <span data-testid="expired">{expired ? 'true' : 'false'}</span>
      <button data-testid="start" onClick={start}>Start</button>
      <button data-testid="stop" onClick={stop}>Stop</button>
      <button data-testid="reset" onClick={reset}>Reset</button>
    </div>
  );
}

describe('useCountdown', () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });

  afterEach(() => {
    cleanup();
    vi.useRealTimers();
  });

  it('displays 03:00 initially', () => {
    render(<TestComponent />);
    expect(screen.getByTestId('display')).toHaveTextContent('03:00');
  });

  it('is not active initially', () => {
    render(<TestComponent />);
    expect(screen.getByTestId('active')).toHaveTextContent('false');
  });

  it('starts countdown and decrements time', () => {
    render(<TestComponent />);
    fireEvent.click(screen.getByTestId('start'));
    expect(screen.getByTestId('active')).toHaveTextContent('true');

    act(() => {
      vi.advanceTimersByTime(1000);
    });
    expect(screen.getByTestId('display')).toHaveTextContent('02:59');
  });

  it('stops at zero', () => {
    const onExpiry = vi.fn();
    render(<TestComponent onExpiry={onExpiry} />);
    fireEvent.click(screen.getByTestId('start'));
    act(() => {
      vi.advanceTimersByTime(181000);
    });
    expect(screen.getByTestId('active')).toHaveTextContent('false');
    expect(onExpiry).toHaveBeenCalled();
  });

  it('stops countdown', () => {
    render(<TestComponent />);
    fireEvent.click(screen.getByTestId('start'));
    fireEvent.click(screen.getByTestId('stop'));
    expect(screen.getByTestId('active')).toHaveTextContent('false');
  });

  it('resets countdown', () => {
    render(<TestComponent />);
    fireEvent.click(screen.getByTestId('start'));
    act(() => {
      vi.advanceTimersByTime(60000);
    });
    expect(screen.getByTestId('display')).toHaveTextContent('02:00');
    fireEvent.click(screen.getByTestId('reset'));
    expect(screen.getByTestId('display')).toHaveTextContent('03:00');
    expect(screen.getByTestId('active')).toHaveTextContent('false');
  });
});
