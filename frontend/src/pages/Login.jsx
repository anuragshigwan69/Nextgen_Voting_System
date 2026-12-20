import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import api, { errorMessage } from '../api.js';
import Alert from '../components/Alert.jsx';
import { useAuth } from '../auth.jsx';

export default function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const { login } = useAuth();
  const [zprn, setZprn] = useState('');
  const [password, setPassword] = useState('');
  const [otp, setOtp] = useState('');
  const [step, setStep] = useState(1);
  const [maskedEmail, setMaskedEmail] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const submitPassword = async (e) => {
    e?.preventDefault();
    setError('');
    setBusy(true);
    try {
      const { data } = await api.post('/api/auth/login', { zprn, password });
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
      const { data } = await api.post('/api/auth/login/verify', { zprn, otp });
      login(data);
      navigate('/student');
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card form-card">
      <h1>Student login</h1>
      <Alert type="success">{location.state?.message}</Alert>
      <Alert>{error}</Alert>

      {step === 1 ? (
        <form onSubmit={submitPassword}>
          <label>ZPRN<input value={zprn} onChange={(e) => setZprn(e.target.value)} required autoFocus /></label>
          <label>Password<input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required /></label>
          <button className="btn btn-block" disabled={busy}>{busy ? 'Checking…' : 'Continue'}</button>
          <p className="center"><Link to="/forgot-password">Forgot password?</Link></p>
        </form>
      ) : (
        <form onSubmit={submitOtp}>
          <p>Enter the code we sent to <strong>{maskedEmail}</strong>.</p>
          <label>OTP
            <input className="otp" inputMode="numeric" maxLength={6} pattern="\d{6}" value={otp}
                   onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))} required autoFocus />
          </label>
          <button className="btn btn-block" disabled={busy}>{busy ? 'Logging in…' : 'Log in'}</button>
          <button type="button" className="btn btn-link" onClick={() => submitPassword()} disabled={busy}>Resend OTP</button>
        </form>
      )}

      <p className="muted center">New here? <Link to="/register">Create an account</Link></p>
    </div>
  );
}
