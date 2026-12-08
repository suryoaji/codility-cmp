import { useState } from 'react';

export const PANELS = [
  ['Overview', 'A quick summary of the product.'],
  ['Specs', 'Weight 1.2 kg · Battery 18 h · 14" display.'],
  ['Reviews', '4.6 average from 312 reviews.'],
];

// Tab bar with one panel per tab. The first tab starts selected; clicking a
// tab selects it and shows only its panel.
export default function Tabs({ panels = PANELS }) {
  const [selected, setSelected] = useState(0);
  return (
    <div>
      <div role="tablist">
        {panels.map(([title], i) => (
          <button key={title} role="tab" data-testid={`tab-${i}`} aria-selected={selected === i} onClick={() => setSelected(i)}>
            {title}
          </button>
        ))}
      </div>
      <p role="tabpanel" data-testid="tab-content">{panels[selected][1]}</p>
    </div>
  );
}
