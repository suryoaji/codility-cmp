import { useCallback, useEffect, useRef, useState } from 'react';

// Given API (fake: 95 items, 500 ms latency, page index 2 fails once).
export function createFakePageApi({ total = 95, latency = 500, failOnce = [2] } = {}) {
  const failing = new Set(failOnce);
  const api = {
    requested: [],
    page(index, size) {
      api.requested.push(index);
      return new Promise((resolve, reject) =>
        setTimeout(() => {
          if (failing.delete(index)) return reject(new Error(`Couldn't load page ${index + 1}`));
          const from = index * size;
          const to = Math.min(total, from + size);
          const items = [];
          for (let i = from; i < to; i++) items.push(`Item ${i + 1}`);
          resolve({ items, hasMore: to < total });
        }, latency),
      );
    },
  };
  return api;
}

const defaultApi = createFakePageApi();

// Infinite list: an IntersectionObserver-style sentinel near the end (here:
// onScroll within 5 rows of the bottom) loads the next page. A ref guards
// against duplicate requests; errors show Retry; the end says "No more items".
export default function PaginatedList({ api = defaultApi, pageSize = 20, rowHeight = 40 }) {
  const [items, setItems] = useState([]);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const nextPage = useRef(0);
  const inFlight = useRef(false); // a ref, not state: updates synchronously

  const loadMore = useCallback(async () => {
    if (inFlight.current || !hasMore) return;
    inFlight.current = true;
    setLoading(true);
    setError(null);
    try {
      const page = await api.page(nextPage.current, pageSize);
      nextPage.current += 1;
      setItems((prev) => [...prev, ...page.items]);
      setHasMore(page.hasMore);
    } catch (e) {
      setError(e.message);
    } finally {
      inFlight.current = false;
      setLoading(false);
    }
  }, [api, pageSize, hasMore]);

  useEffect(() => {
    loadMore();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const onScroll = (e) => {
    const el = e.currentTarget;
    const rowsLeft = (el.scrollHeight - el.scrollTop - el.clientHeight) / rowHeight;
    if (rowsLeft <= 5 && !error) loadMore();
  };

  return (
    <div>
      <p data-testid="page-count">{items.length} items loaded</p>
      <div data-testid="page-list" onScroll={onScroll} style={{ height: 320, overflowY: 'auto' }}>
        {items.map((item, i) => (
          <div key={item} data-testid={`page-row-${i + 1}`} style={{ height: rowHeight }}>{item}</div>
        ))}
        {loading && <p data-testid="page-loading">Loading…</p>}
        {error && (
          <p>
            <span data-testid="page-error">{error}</span>{' '}
            <button data-testid="page-retry" onClick={loadMore}>Retry</button>
          </p>
        )}
        {!hasMore && <p data-testid="page-end">No more items</p>}
      </div>
    </div>
  );
}
