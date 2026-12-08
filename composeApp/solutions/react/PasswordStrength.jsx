import { useState } from 'react';

export const RULES = [
  ['rule-length', 'At least 8 characters', (p) => p.length >= 8],
  ['rule-digit', 'Contains a digit', (p) => /\d/.test(p)],
  ['rule-upper', 'Contains an uppercase letter', (p) => /[A-Z]/.test(p)],
  ['rule-symbol', 'Contains a symbol', (p) => /[^A-Za-z0-9\s]/.test(p)],
];

export function passwordStrength(p) {
  if (!p) return 'Enter a password';
  const met = RULES.filter(([, , check]) => check(p)).length;
  return met <= 1 ? 'Weak' : met <= 3 ? 'Medium' : 'Strong';
}

// Password field with a live checklist and a Weak / Medium / Strong label
// (0–1, 2–3, 4 rules met). Show/Hide toggles masking.
export default function PasswordStrength() {
  const [password, setPassword] = useState('');
  const [visible, setVisible] = useState(false);
  const met = RULES.filter(([, , check]) => check(password)).length;
  return (
    <div>
      <input
        data-testid="password-input"
        type={visible ? 'text' : 'password'}
        value={password}
        onChange={(e) => setPassword(e.target.value)}
      />
      <button data-testid="password-toggle" onClick={() => setVisible(!visible)}>{visible ? 'Hide' : 'Show'}</button>
      <progress max={RULES.length} value={met} />
      <p data-testid="strength-label">{passwordStrength(password)}</p>
      <ul>
        {RULES.map(([id, text, check]) => (
          <li key={id} data-testid={id} aria-checked={check(password)}>
            {check(password) ? '✓' : '○'} {text}
          </li>
        ))}
      </ul>
    </div>
  );
}
