import { useState } from 'react';

const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
export const isValidEmail = (email) => EMAIL.test(email.trim());

// Email + password + confirm. Each error shows only once its field is
// non-empty and invalid. Submit is enabled only when everything is valid and
// replaces the form with "Welcome, <email>".
export default function SignupForm() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [submitted, setSubmitted] = useState(null);

  if (submitted) return <p data-testid="signup-success">Welcome, {submitted}</p>;

  const emailOk = isValidEmail(email);
  const passwordOk = password.length >= 8;
  const confirmOk = confirm !== '' && confirm === password;

  return (
    <form onSubmit={(e) => { e.preventDefault(); setSubmitted(email.trim()); }}>
      <input data-testid="email-input" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} />
      {email && !emailOk && <p data-testid="email-error">Enter a valid email</p>}
      <input data-testid="password-input" type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} />
      {password && !passwordOk && <p data-testid="password-error">At least 8 characters</p>}
      <input data-testid="confirm-input" type="password" placeholder="Confirm password" value={confirm} onChange={(e) => setConfirm(e.target.value)} />
      {confirm && !confirmOk && <p data-testid="confirm-error">Passwords don't match</p>}
      <button data-testid="submit" type="submit" disabled={!(emailOk && passwordOk && confirmOk)}>Create account</button>
    </form>
  );
}
