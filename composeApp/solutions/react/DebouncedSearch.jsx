import { useEffect, useState } from 'react';

const COUNTRIES = [
  'Argentina', 'Australia', 'Austria', 'Belgium', 'Brazil', 'Canada', 'Chile', 'China', 'Denmark', 'Egypt',
  'Finland', 'France', 'Germany', 'India', 'Indonesia', 'Ireland', 'Italy', 'Japan', 'Kenya', 'Malaysia',
  'Mexico', 'Netherlands', 'Norway', 'Peru', 'Philippines', 'Portugal', 'Singapore', 'Spain', 'Sweden', 'Thailand',
];

// Given API (fake: 400 ms latency, can fail once).
export function createFakeSearchApi(latency = 400) {
  const api = {
    queries: [],
    failNext: false,
    search(query) {
      api.queries.push(query);
      return new Promise((resolve, reject) =>
        setTimeout(() => {
          if (api.failNext) {
            api.failNext = false;
            reject(new Error('Network error'));
          } else {
            resolve(COUNTRIES.filter((c) => c.toLowerCase().includes(query.toLowerCase())));
          }
        }, latency),
      );
    },
  };
  return api;
}

const defaultApi = createFakeSearchApi();

// Search-as-you-type: 300 ms debounce, 2+ characters, loading / results /
// empty / error + retry. The effect cleanup clears the timer and marks the
// request stale, so an older response can never overwrite newer results.
export default function DebouncedSearch({ api = defaultApi, debounceMs = 300 }) {
  const [query, setQuery] = useState('');
  const [retry, setRetry] = useState(0);
  const [state, setState] = useState({ kind: 'idle' });

  useEffect(() => {
    const q = query.trim();
    if (q.length < 2) {
      setState({ kind: 'idle' });
      return undefined;
    }
    let stale = false;
    const timer = setTimeout(async () => {
      setState({ kind: 'loading' });
      try {
        const items = await api.search(q);
        if (!stale) setState(items.length ? { kind: 'results', items } : { kind: 'empty', query: q });
      } catch (e) {
        if (!stale) setState({ kind: 'error', message: e.message });
      }
    }, debounceMs);
    return () => {
      stale = true;
      clearTimeout(timer);
    };
  }, [query, retry, api, debounceMs]);

  return (
    <div>
      <input data-testid="dsearch-input" placeholder="Search countries" value={query} onChange={(e) => setQuery(e.target.value)} />
      {state.kind === 'idle' && <p data-testid="dsearch-hint">Type at least 2 letters</p>}
      {state.kind === 'loading' && <p data-testid="dsearch-loading" aria-busy="true">Loading…</p>}
      {state.kind === 'results' && (
        <ul>
          {state.items.map((item) => <li key={item} data-testid="dsearch-result">{item}</li>)}
        </ul>
      )}
      {state.kind === 'empty' && <p data-testid="dsearch-empty">No matches for “{state.query}”</p>}
      {state.kind === 'error' && (
        <p>
          <span data-testid="dsearch-error">{state.message}</span>{' '}
          <button data-testid="dsearch-retry" onClick={() => setRetry((r) => r + 1)}>Retry</button>
        </p>
      )}
    </div>
  );
}
