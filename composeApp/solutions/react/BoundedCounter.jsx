import { useState } from 'react';

// Counter limited to min..max. "−" is disabled at min, "+" at max,
// Reset returns to min and is disabled when already there.
export default function BoundedCounter({ min = 0, max = 10 }) {
  const [value, setValue] = useState(min);
  return (
    <div>
      <button data-testid="decrement" disabled={value <= min} onClick={() => setValue(value - 1)}>−</button>
      <span data-testid="counter-value">{value}</span>
      <button data-testid="increment" disabled={value >= max} onClick={() => setValue(value + 1)}>+</button>
      <p>Range {min}–{max}</p>
      <button data-testid="reset" disabled={value === min} onClick={() => setValue(min)}>Reset</button>
    </div>
  );
}
