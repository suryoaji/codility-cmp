import { useEffect, useRef, useState } from 'react';

// Given API (fake: 600 ms latency; scripted outcomes, then success).
export function createFakeFeedApi({ outcomes = [false], latency = 600 } = {}) {
  const script = [...outcomes];
  const api = {
    calls: 0,
    load() {
      api.calls += 1;
      const version = api.calls;
      return new Promise((resolve, reject) =>
        setTimeout(() => {
          const ok = script.length ? script.shift() : true;
          if (!ok) reject(new Error('Server error (500)'));
          else resolve([1, 2, 3, 4, 5].map((i) => `Post ${i} · version ${version}`));
        }, latency),
      );
    },
  };
  return api;
}

const defaultApi = createFakeFeedApi();

// One state object for the whole screen:
// { kind: 'loading' } | { kind: 'failed', message } |
// { kind: 'content', posts, refreshing, refreshError }
// Refresh keeps old posts visible; a failed refresh keeps them too.
export default function RefreshableFeed({ api = defaultApi }) {
  const [state, setState] = useState({ kind: 'loading' });
  const stateRef = useRef(state);
  stateRef.current = state;

  const load = async (refresh) => {
    const current = stateRef.current;
    const keep = refresh && current.kind === 'content';
    setState(keep ? { ...current, refreshing: true, refreshError: null } : { kind: 'loading' });
    try {
      const posts = await api.load();
      setState({ kind: 'content', posts, refreshing: false, refreshError: null });
    } catch (e) {
      setState(keep
        ? { ...current, refreshing: false, refreshError: `Couldn't refresh: ${e.message}` }
        : { kind: 'failed', message: e.message });
    }
  };

  useEffect(() => {
    load(false);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  if (state.kind === 'loading') return <p data-testid="feed-loading" aria-busy="true">Loading…</p>;
  if (state.kind === 'failed') {
    return (
      <div>
        <p data-testid="feed-error">{state.message}</p>
        <button data-testid="feed-retry" onClick={() => load(false)}>Retry</button>
      </div>
    );
  }
  return (
    <div>
      <button data-testid="feed-refresh" disabled={state.refreshing} onClick={() => load(true)}>Refresh</button>
      {state.refreshing && <span data-testid="feed-refreshing">Refreshing…</span>}
      {state.refreshError && <p data-testid="feed-refresh-error">{state.refreshError}</p>}
      <ul>
        {state.posts.map((p) => <li key={p} data-testid="feed-post">{p}</li>)}
      </ul>
    </div>
  );
}
