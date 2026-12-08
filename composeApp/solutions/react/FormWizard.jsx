import { useState } from 'react';

const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;

// Three steps: Account (email), Profile (name, age 18–120), Review.
// All values live in this component (not in the step), so Back keeps them.
export default function FormWizard() {
  const [step, setStep] = useState(1);
  const [form, setForm] = useState({ email: '', name: '', age: '' });
  const [done, setDone] = useState(false);
  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const emailOk = EMAIL.test(form.email.trim());
  const ageNum = Number(form.age);
  const ageOk = /^\d+$/.test(form.age) && ageNum >= 18 && ageNum <= 120;
  const stepValid = step === 1 ? emailOk : step === 2 ? form.name.trim() !== '' && ageOk : true;

  if (done) return <p data-testid="wiz-done">Account created for {form.name.trim()}</p>;

  return (
    <div>
      <p data-testid="wiz-step">Step {step} of 3</p>
      <progress max={3} value={step} />
      {step === 1 && (
        <>
          <input data-testid="wiz-email" placeholder="Email" value={form.email} onChange={set('email')} />
          {form.email && !emailOk && <p data-testid="wiz-error">Enter a valid email</p>}
        </>
      )}
      {step === 2 && (
        <>
          <input data-testid="wiz-name" placeholder="Name" value={form.name} onChange={set('name')} />
          <input data-testid="wiz-age" placeholder="Age" inputMode="numeric" value={form.age} onChange={set('age')} />
          {form.age && !ageOk && <p data-testid="wiz-error">Age must be 18–120</p>}
        </>
      )}
      {step === 3 && (
        <pre data-testid="wiz-summary">{`Email: ${form.email.trim()}\nName: ${form.name.trim()}\nAge: ${form.age}`}</pre>
      )}
      <button data-testid="wiz-back" disabled={step === 1} onClick={() => setStep(step - 1)}>Back</button>
      {step < 3 ? (
        <button data-testid="wiz-next" disabled={!stepValid} onClick={() => setStep(step + 1)}>Next</button>
      ) : (
        <button data-testid="wiz-submit" onClick={() => setDone(true)}>Submit</button>
      )}
    </div>
  );
}
