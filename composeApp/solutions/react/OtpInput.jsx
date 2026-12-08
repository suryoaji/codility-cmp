import { useState } from 'react';

// 6-digit code entry. One input (visually hidden over six boxes) gives
// auto-advance, backspace and paste for free. Digits only. A full code is
// checked at once: correct → "Verified"; wrong → message and the boxes clear.
export default function OtpInput({ length = 6, correctCode = '123456' }) {
  const [code, setCode] = useState('');
  const [status, setStatus] = useState(`Enter the ${length}-digit code`);

  const onInput = (raw) => {
    const digits = raw.replace(/\D/g, '').slice(0, length);
    if (digits.length === length && digits !== correctCode) {
      setCode('');
      setStatus('Wrong code, try again');
    } else {
      setCode(digits);
      setStatus(digits.length === length ? 'Verified' : `Enter the ${length}-digit code`);
    }
  };

  return (
    <div>
      <label style={{ position: 'relative', display: 'inline-flex', gap: 8 }}>
        {Array.from({ length }, (_, i) => (
          <span key={i} data-testid={`otp-box-${i}`} className={i === code.length ? 'box active' : 'box'}>
            {code[i] ?? ''}
          </span>
        ))}
        <input
          data-testid="otp-field"
          inputMode="numeric"
          autoComplete="one-time-code"
          value={code}
          onChange={(e) => onInput(e.target.value)}
          style={{ position: 'absolute', inset: 0, opacity: 0 }}
        />
      </label>
      <p data-testid="otp-status">{status}</p>
      <button data-testid="otp-clear" onClick={() => onInput('')}>Clear</button>
    </div>
  );
}
