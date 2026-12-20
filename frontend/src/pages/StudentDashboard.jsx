import { useCallback, useEffect, useState } from 'react';
import api, { errorMessage, photoSrc } from '../api.js';
import Alert from '../components/Alert.jsx';
import ElectionBadge from '../components/ElectionBadge.jsx';

export default function StudentDashboard() {
  const [profile, setProfile] = useState(null);
  const [election, setElection] = useState(null);
  const [ballot, setBallot] = useState([]);
  const [selected, setSelected] = useState({});
  const [message, setMessage] = useState({ type: '', text: '' });
  const [busyPosition, setBusyPosition] = useState(null);

  const load = useCallback(async () => {
    try {
      const [me, el, bal] = await Promise.all([
        api.get('/api/student/me'),
        api.get('/api/public/election'),
        api.get('/api/public/ballot'),
      ]);
      setProfile(me.data);
      setElection(el.data);
      setBallot(bal.data);
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const castVote = async (position) => {
    const candidateId = selected[position.id];
    const candidate = position.candidates.find((c) => c.id === candidateId);
    if (!candidate) return;
    if (!window.confirm(`Vote for ${candidate.name} as ${position.name}? You cannot change it later.`)) return;

    setBusyPosition(position.id);
    try {
      await api.post('/api/student/votes', { candidateId });
      setMessage({ type: 'success', text: `Your vote for ${position.name} has been recorded.` });
      await load();
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    } finally {
      setBusyPosition(null);
    }
  };

  if (!profile || !election) return <p className="muted">Loading your ballot…</p>;

  const voted = new Set(profile.votedPositionIds);
  const open = election.status === 'ACTIVE';
  const done = ballot.length > 0 && ballot.every((p) => voted.has(p.id));

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Your ballot</h1>
          <p className="muted">{profile.name} · {profile.zprn} · {profile.className} {profile.division}</p>
        </div>
        <ElectionBadge status={election.status} />
      </div>

      <Alert type={message.type}>{message.text}</Alert>
      {!open && <Alert type="info">Voting is closed right now. Check back when the admin opens the election.</Alert>}
      {done && <Alert type="success">You have voted in every position. Thank you!</Alert>}
      {ballot.length === 0 && <p className="muted">No positions have been added yet.</p>}

      {ballot.map((position) => {
        const hasVoted = voted.has(position.id);
        return (
          <section key={position.id} className="card">
            <div className="section-head">
              <h2>{position.name}</h2>
              {hasVoted && <span className="badge badge-green">✓ Voted</span>}
            </div>
            <div className="grid grid-3">
              {position.candidates.map((c) => (
                <label key={c.id}
                       className={`candidate ${selected[position.id] === c.id ? 'candidate-selected' : ''} ${hasVoted || !open ? 'candidate-disabled' : ''}`}>
                  <input type="radio" name={`position-${position.id}`} disabled={hasVoted || !open}
                         checked={selected[position.id] === c.id}
                         onChange={() => setSelected({ ...selected, [position.id]: c.id })} />
                  {c.photoUrl
                    ? <img src={photoSrc(c.photoUrl)} alt={c.name} />
                    : <div className="avatar">{c.name.charAt(0)}</div>}
                  <strong>{c.name}</strong>
                  {c.description && <span className="muted small">{c.description}</span>}
                </label>
              ))}
            </div>
            {!hasVoted && open && position.candidates.length > 0 && (
              <button className="btn" disabled={!selected[position.id] || busyPosition === position.id}
                      onClick={() => castVote(position)}>
                {busyPosition === position.id ? 'Submitting…' : `Vote for ${position.name}`}
              </button>
            )}
          </section>
        );
      })}
    </div>
  );
}
