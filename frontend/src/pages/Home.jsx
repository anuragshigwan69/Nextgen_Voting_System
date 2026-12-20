import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api.js';
import ElectionBadge from '../components/ElectionBadge.jsx';
import { useAuth } from '../auth.jsx';

export default function Home() {
  const { user } = useAuth();
  const [election, setElection] = useState(null);
  const [ballot, setBallot] = useState([]);

  useEffect(() => {
    api.get('/api/public/election').then((r) => setElection(r.data)).catch(() => {});
    api.get('/api/public/ballot').then((r) => setBallot(r.data)).catch(() => {});
  }, []);

  const candidateCount = ballot.reduce((n, p) => n + p.candidates.length, 0);

  return (
    <div className="home">
      <section className="hero">
        <h1>College elections, done right.</h1>
        <p className="lead">
          Secure online voting for your department: email OTP login, one vote per position,
          and instant results.
        </p>
        {election && <ElectionBadge status={election.status} />}
        <div className="hero-actions">
          {!user && <Link className="btn" to="/login">Log in to vote</Link>}
          {!user && <Link className="btn btn-outline" to="/register">Create an account</Link>}
          {user?.role === 'STUDENT' && <Link className="btn" to="/student">Go to my ballot</Link>}
          {user?.role === 'ADMIN' && <Link className="btn" to="/admin">Open dashboard</Link>}
        </div>
      </section>

      <section className="grid grid-3">
        <div className="card stat"><span className="stat-value">{ballot.length}</span>positions</div>
        <div className="card stat"><span className="stat-value">{candidateCount}</span>candidates</div>
        <div className="card stat"><span className="stat-value">1</span>vote per position</div>
      </section>

      <section className="card">
        <h2>How it works</h2>
        <ol className="steps">
          <li>Register with your ZPRN and college email, then confirm the OTP we email you.</li>
          <li>Log in with your ZPRN and password, plus a fresh OTP each time.</li>
          <li>When the admin opens voting, pick one candidate for each position.</li>
        </ol>
      </section>
    </div>
  );
}
