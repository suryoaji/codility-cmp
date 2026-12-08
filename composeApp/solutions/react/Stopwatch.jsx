import { useEffect, useState } from 'react';

export const formatStopwatch = (ms) => {
  const tenths = Math.floor(ms / 100);
  const minutes = Math.floor(tenths / 600);
  const seconds = Math.floor(tenths / 10) % 60;
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}.${tenths % 10}`;
};

// Start / Pause / Resume / Lap / Reset. Elapsed = banked time + (now − start
// of this run) from Date.now(); the interval only re-renders, it never counts
// time (counting ticks drifts when the tab is throttled).
export default function Stopwatch() {
  const [runStart, setRunStart] = useState(null); // ms timestamp, or null when paused
  const [banked, setBanked] = useState(0);
  const [laps, setLaps] = useState([]);
  const [, setTick] = useState(0);

  useEffect(() => {
    if (runStart === null) return undefined;
    const id = setInterval(() => setTick((t) => t + 1), 50);
    return () => clearInterval(id);
  }, [runStart]);

  const running = runStart !== null;
  const elapsed = banked + (running ? Date.now() - runStart : 0);

  const toggle = () => {
    if (running) {
      setBanked(elapsed); // pause: bank what has run so far
      setRunStart(null);
    } else {
      setRunStart(Date.now());
    }
  };

  return (
    <div>
      <p data-testid="sw-time">{formatStopwatch(elapsed)}</p>
      <button data-testid="sw-start" onClick={toggle}>{running ? 'Pause' : elapsed > 0 ? 'Resume' : 'Start'}</button>
      <button data-testid="sw-lap" disabled={!running} onClick={() => setLaps([elapsed, ...laps])}>Lap</button>
      <button
        data-testid="sw-reset"
        disabled={running || elapsed === 0}
        onClick={() => {
          setBanked(0);
          setLaps([]);
        }}
      >
        Reset
      </button>
      <ol>
        {laps.map((lap, i) => (
          <li key={laps.length - i} data-testid={`sw-lap-${laps.length - i}`}>
            Lap {laps.length - i} {formatStopwatch(lap)}
          </li>
        ))}
      </ol>
    </div>
  );
}
