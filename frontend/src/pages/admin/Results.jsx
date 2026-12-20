import { useCallback, useEffect, useState } from 'react';
import api, { errorMessage, photoSrc } from '../../api.js';
import Alert from '../../components/Alert.jsx';

export default function Results() {
  const [results, setResults] = useState([]);
  const [error, setError] = useState('');

  const load = useCallback(() => {
    api.get('/api/admin/results').then((r) => setResults(r.data)).catch((err) => setError(errorMessage(err)));
  }, []);

  useEffect(() => { load(); }, [load]);

  return (
    <div>
      <Alert>{error}</Alert>
      <div className="actions">
        <button className="btn btn-outline" onClick={load}>Refresh</button>
        <button className="btn btn-outline" onClick={() => window.print()}>Print</button>
      </div>
      {results.length === 0 && <p className="muted">No positions yet.</p>}
      {results.map((r) => {
        const top = r.candidates[0]?.votes ?? 0;
        return (
          <section key={r.positionId} className="card">
            <div className="section-head">
              <h2>{r.positionName}</h2>
              <span className="muted">{r.totalVotes} vote(s)</span>
            </div>
            {r.candidates.map((c) => {
              const percent = r.totalVotes ? Math.round((c.votes / r.totalVotes) * 100) : 0;
              const leading = top > 0 && c.votes === top;
              return (
                <div key={c.id} className="result-row">
                  {c.photoUrl ? <img src={photoSrc(c.photoUrl)} alt={c.name} /> : <div className="avatar avatar-small">{c.name.charAt(0)}</div>}
                  <div className="result-body">
                    <div className="result-label">
                      <strong>{c.name} {leading && <span className="badge badge-green">Leading</span>}</strong>
                      <span>{c.votes} ({percent}%)</span>
                    </div>
                    <div className="bar"><div className="bar-fill" style={{ width: `${percent}%` }} /></div>
                  </div>
                </div>
              );
            })}
            {r.candidates.length === 0 && <p className="muted">No candidates.</p>}
          </section>
        );
      })}
    </div>
  );
}
