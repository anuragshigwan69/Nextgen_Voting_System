import { useCallback, useEffect, useState } from 'react';
import api, { errorMessage } from '../../api.js';
import Alert from '../../components/Alert.jsx';
import ElectionBadge from '../../components/ElectionBadge.jsx';

export default function Overview() {
  const [stats, setStats] = useState(null);
  const [message, setMessage] = useState({ type: '', text: '' });
  const [busy, setBusy] = useState(false);

  const load = useCallback(() => {
    api.get('/api/admin/stats').then((r) => setStats(r.data))
      .catch((err) => setMessage({ type: 'error', text: errorMessage(err) }));
  }, []);

  useEffect(() => { load(); }, [load]);

  const action = async (name, confirmText) => {
    if (confirmText && !window.confirm(confirmText)) return;
    setBusy(true);
    try {
      await api.post(`/api/admin/election/${name}`);
      setMessage({ type: 'success', text: `Election ${name === 'reset' ? 'reset' : name === 'start' ? 'started' : 'stopped'}.` });
      load();
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    } finally {
      setBusy(false);
    }
  };

  if (!stats) return <p className="muted">Loading…</p>;
  const turnout = stats.verifiedStudents ? Math.round((stats.voters / stats.verifiedStudents) * 100) : 0;

  return (
    <div>
      <Alert type={message.type}>{message.text}</Alert>
      <div className="grid grid-4">
        <div className="card stat"><span className="stat-value">{stats.verifiedStudents}</span>verified students</div>
        <div className="card stat"><span className="stat-value">{stats.voters}</span>have voted ({turnout}%)</div>
        <div className="card stat"><span className="stat-value">{stats.positions}</span>positions</div>
        <div className="card stat"><span className="stat-value">{stats.candidates}</span>candidates</div>
      </div>

      <section className="card">
        <div className="section-head">
          <h2>Election control</h2>
          <ElectionBadge status={stats.electionStatus} />
        </div>
        <p className="muted">Students can only vote while the election is running. Positions and candidates can only be deleted while it is stopped.</p>
        <div className="actions">
          <button className="btn" disabled={busy || stats.electionStatus === 'ACTIVE'} onClick={() => action('start')}>Start election</button>
          <button className="btn btn-outline" disabled={busy || stats.electionStatus !== 'ACTIVE'}
                  onClick={() => action('stop', 'Stop the election? Students will no longer be able to vote.')}>Stop election</button>
          <button className="btn btn-danger" disabled={busy}
                  onClick={() => action('reset', 'Reset the election? This deletes ALL votes and cannot be undone.')}>Reset (delete all votes)</button>
        </div>
      </section>
    </div>
  );
}
