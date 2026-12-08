import { useState } from 'react';

export const TAGS = ['Kotlin', 'Dart', 'Swift', 'JavaScript', 'Rust', 'Go'];

// Pick up to max tags. Clicking toggles a tag; once max are chosen the rest
// are disabled. Shows "n/max selected" and a Clear action.
export default function TagSelector({ options = TAGS, max = 3 }) {
  const [chosen, setChosen] = useState([]);
  const toggle = (tag) => setChosen(chosen.includes(tag) ? chosen.filter((t) => t !== tag) : [...chosen, tag]);
  return (
    <div>
      {options.map((tag) => {
        const on = chosen.includes(tag);
        return (
          <button key={tag} data-testid={`tag-${tag}`} aria-pressed={on} disabled={!on && chosen.length >= max} onClick={() => toggle(tag)}>
            {tag}
          </button>
        );
      })}
      <p data-testid="tag-count">{chosen.length}/{max} selected</p>
      <button data-testid="tag-clear" disabled={chosen.length === 0} onClick={() => setChosen([])}>Clear</button>
    </div>
  );
}
