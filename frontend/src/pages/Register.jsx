import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { errorMessage } from '../api.js';
import Alert from '../components/Alert.jsx';

const EMPTY = { name: '', zprn: '', email: '', className: '', division: '', password: '' };

export default function Register() {
  const navigate = useNavigate();
  const [form, setForm] = useState(EMPTY);
  const [step, setStep] = useState(1);
  const [otp, setOtp] = useState('');
  const [maskedEmail, setMaskedEmail] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const update = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submitDetails = async (e) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const { data } = await api.post('/api/auth/register', form);
      setMaskedEmail(data.maskedEmail);
      setStep(2);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const submitOtp = async (e) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      await api.post('/api/auth/register/verify', { email: form.email, otp });
      navigate('/login', { state: { message: 'Email verified. You can log in now.' } });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card form-card">
      <h1>Create your account</h1>
      <Alert>{error}</Alert>

      {step === 1 ? (
        <form onSubmit={submitDetails}>
          <label>Full name<input name="name" value={form.name} onChange={update} required /></label>
          <label>ZPRN<input name="zprn" value={form.zprn} onChange={update} required /></label>
          <label>College email<input type="email" name="email" value={form.email} onChange={update} required /></label>
          <div className="row">
            <label>Class<input name="className" placeholder="e.g. TE" value={form.className} onChange={update} required /></label>
            <label>Division<input name="division" placeholder="e.g. A" value={form.division} onChange={update} required /></label>
          </div>
          <label>Password<input type="password" name="password" minLength={8} value={form.password} onChange={update} required /></label>
          <p className="hint">At least 8 characters.</p>
          <button className="btn btn-block" disabled={busy}>{busy ? 'Sending OTP…' : 'Send OTP'}</button>
        </form>
      ) : (
        <form onSubmit={submitOtp}>
          <p>We sent a 6-digit code to <strong>{maskedEmail}</strong>. It expires in 5 minutes.</p>
          <label>OTP
            <input className="otp" inputMode="numeric" maxLength={6} pattern="\d{6}" value={otp}
                   onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))} required autoFocus />
          </label>
          <button className="btn btn-block" disabled={busy}>{busy ? 'Checking…' : 'Verify email'}</button>
          <button type="button" className="btn btn-link" onClick={() => setStep(1)}>Change details or resend</button>
        </form>
      )}

      <p className="muted center">Already registered? <Link to="/login">Log in</Link></p>
    </div>
  );
}
