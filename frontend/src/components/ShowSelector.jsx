import { useState } from 'react';
import { getShows } from '../api/api';
import { Loader2 } from 'lucide-react';

export function ShowSelector({ onShowSelect }) {
  const [shows, setShows] = useState([]);
  const [selectedShowId, setSelectedShowId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchShows = async () => {
    try {
      setLoading(true);
      const response = await getShows();
      setShows(response.data || []);
      if (response.data && response.data.length > 0) {
        setSelectedShowId(response.data[0].id);
        if (onShowSelect) onShowSelect(response.data[0].id);
      }
    } catch (err) {
      setError('Failed to load shows');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="cards p-6 rounded-xl border border-muted-border flex flex-col items-center justify-center gap-3">
        <Loader2 className="w-6 h-6 text-primary animate-spin" />
        <p className="text-secondary-text">Loading shows...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="cards p-6 rounded-xl border border-muted-border text-center">
        <p className="text-secondary-text">{error}</p>
      </div>
    );
  }

  return (
    <div className="cards p-6 rounded-xl border border-muted-border">
      <h2 className="text-lg font-semibold text-primary-text mb-4">Select a Show</h2>
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {shows.map((show) => {
          const isSelected = show.id === selectedShowId;
          return (
            <button
              key={show.id}
              onClick={() => {
                setSelectedShowId(show.id);
                if (onShowSelect) onShowSelect(show.id);
              }}
              className={`flex flex-col gap-2 p-4 rounded-lg border transition-all ${
                isSelected
                  ? 'border-primary bg-primary/10'
                  : 'border-muted-border hover:border-highlights'
              }`}
            >
              <h3 className="font-semibold text-primary-text">{show.title}</h3>
              <p className="text-secondary-text text-sm">{show.venue}</p>
              <p className="text-secondary-text text-sm">
                {new Date(show.showTime).toLocaleString()}
              </p>
              <p className="text-primary font-bold">$ {parseFloat(show.ticketPrice).toFixed(2)}</p>
            </button>
          );
        })}
      </div>
    </div>
  );
}
