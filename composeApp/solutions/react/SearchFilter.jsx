import { useState } from 'react';

export const FRUITS = [
  'Apple', 'Apricot', 'Banana', 'Blackberry', 'Blueberry', 'Cherry',
  'Grape', 'Mango', 'Orange', 'Papaya', 'Pineapple', 'Strawberry',
];

// Case-insensitive substring filter on the trimmed query.
export function filterItems(items, query) {
  const q = query.trim().toLowerCase();
  return q ? items.filter((i) => i.toLowerCase().includes(q)) : items;
}

function Highlight({ text, query }) {
  const start = query ? text.toLowerCase().indexOf(query.toLowerCase()) : -1;
  if (start < 0) return text;
  return (
    <>
      {text.slice(0, start)}
      <b>{text.slice(start, start + query.length)}</b>
      {text.slice(start + query.length)}
    </>
  );
}

// Live search over a fixed list. Matches are case-insensitive on the trimmed
// query, the matched part is bold, a counter shows "N results", and an empty
// state names the query.
export default function SearchFilter({ items = FRUITS }) {
  const [query, setQuery] = useState('');
  const results = filterItems(items, query);
  const q = query.trim();
  return (
    <div>
      <input data-testid="search-input" placeholder="Search fruit" value={query} onChange={(e) => setQuery(e.target.value)} />
      <p data-testid="search-count">{results.length === 1 ? '1 result' : `${results.length} results`}</p>
      {results.length === 0 && <p data-testid="search-empty">No results for “{q}”</p>}
      <ul>
        {results.map((item) => (
          <li key={item} data-testid="search-result"><Highlight text={item} query={q} /></li>
        ))}
      </ul>
    </div>
  );
}
