import { useState } from 'react';

export const SECTIONS = [
  ['Shipping', 'Orders ship within 2 business days. Tracking is emailed once the parcel leaves.'],
  ['Returns', 'Return unused items within 30 days for a full refund.'],
  ['Warranty', 'Hardware is covered for 12 months against manufacturing defects.'],
];

// Accordion where at most one section is open. Clicking a closed header opens
// it (closing any other); clicking the open header closes it.
export default function Accordion({ sections = SECTIONS }) {
  const [open, setOpen] = useState(null);
  return (
    <div>
      {sections.map(([title, body], i) => (
        <section key={title}>
          <button
            data-testid={`accordion-header-${i}`}
            aria-expanded={open === i}
            onClick={() => setOpen(open === i ? null : i)}
          >
            {title} {open === i ? '−' : '+'}
          </button>
          {open === i && <p data-testid={`accordion-body-${i}`}>{body}</p>}
        </section>
      ))}
    </div>
  );
}
