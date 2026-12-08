import { useState } from 'react';

export const PRODUCTS = [
  { id: 'notebook', name: 'Notebook', cents: 450 },
  { id: 'pen', name: 'Pen', cents: 125 },
  { id: 'backpack', name: 'Backpack', cents: 2999 },
];
const FREE_SHIPPING_CENTS = 5000;

export const formatCents = (cents) => `$${Math.floor(cents / 100)}.${String(cents % 100).padStart(2, '0')}`;

// Quantities per product with + / − (− disabled at 0), a live total, a free
// shipping hint (free from $50.00) and Checkout enabled only when the cart is
// not empty. Money is kept in integer cents.
export default function ShoppingCart({ products = PRODUCTS }) {
  const [qty, setQty] = useState({});
  const q = (id) => qty[id] ?? 0;
  const total = products.reduce((s, p) => s + p.cents * q(p.id), 0);
  return (
    <div>
      {products.map((p) => (
        <div key={p.id}>
          {p.name} {formatCents(p.cents)}
          <button data-testid={`dec-${p.id}`} disabled={q(p.id) === 0} onClick={() => setQty({ ...qty, [p.id]: q(p.id) - 1 })}>−</button>
          <span data-testid={`qty-${p.id}`}>{q(p.id)}</span>
          <button data-testid={`inc-${p.id}`} onClick={() => setQty({ ...qty, [p.id]: q(p.id) + 1 })}>+</button>
        </div>
      ))}
      <p>Total <span data-testid="cart-total">{formatCents(total)}</span></p>
      <p data-testid="shipping-note">
        {total >= FREE_SHIPPING_CENTS ? 'Free shipping' : `Add ${formatCents(FREE_SHIPPING_CENTS - total)} for free shipping`}
      </p>
      <button data-testid="checkout" disabled={total === 0}>Checkout</button>
    </div>
  );
}
