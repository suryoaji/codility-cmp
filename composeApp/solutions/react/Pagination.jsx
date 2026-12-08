import { useState } from 'react';

// Pages through "Item 1".."Item total", pageSize per page. Prev is disabled
// on the first page, Next on the last; label reads "Page x of y".
export default function Pagination({ total = 23, pageSize = 5 }) {
  const [page, setPage] = useState(1);
  const pages = Math.max(1, Math.ceil(total / pageSize));
  const first = (page - 1) * pageSize + 1;
  const last = Math.min(total, page * pageSize);
  const items = [];
  for (let n = first; n <= last; n++) items.push(n);
  return (
    <div>
      <ul>
        {items.map((n) => <li key={n} data-testid={`page-item-${n}`}>Item {n}</li>)}
      </ul>
      <button data-testid="page-prev" disabled={page <= 1} onClick={() => setPage(page - 1)}>‹ Prev</button>
      <span data-testid="page-label">Page {page} of {pages}</span>
      <button data-testid="page-next" disabled={page >= pages} onClick={() => setPage(page + 1)}>Next ›</button>
    </div>
  );
}
