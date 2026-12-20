import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api, { errorMessage } from '../api.js';
import Alert from '../components/Alert.jsx';

export default function ForgotPassword() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [otp, setOtp] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [step, setStep] = useState(1);
  const [info, setInfo] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const requestOtp = async (e) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const { data } = await api.post('/api/auth/forgot-password', { email });
      setInfo(data.message);
      setStep(2);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const reset = async (e) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      await api.post('/api/auth/reset-password', { email, otp, newPassword });
      navigate('/login', { state: { message: 'Password changed. Log in with your new password.' } });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card form-card">
      <h1>Reset password</h1>
      <Alert type="success">{info}</Alert>
      <Alert>{error}</Alert>
      {step === 1 ? (
        <form onSubmit={requestOtp}>
          <label>College email<input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoFocus /></label>
          <button className="btn btn-block" disabled={busy}>{busy ? 'Sending…' : 'Send OTP'}</button>
        </form>
      ) : (
        <form onSubmit={reset}>
          <label>OTP
            <input className="otp" inputMode="numeric" maxLength={6} pattern="\d{6}" value={otp}
                   onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))} required autoFocus />
          </label>
          <label>New password<input type="password" minLength={8} value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required /></label>
          <button className="btn btn-block" disabled={busy}>{busy ? 'Saving…' : 'Change password'}</button>
        </form>
      )}
    </div>
  );
}
