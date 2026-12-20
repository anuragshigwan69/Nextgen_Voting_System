import { useCallback, useEffect, useRef, useState } from 'react';
import api, { errorMessage, photoSrc } from '../../api.js';
import Alert from '../../components/Alert.jsx';

export default function Candidates() {
  const [candidates, setCandidates] = useState([]);
  const [positions, setPositions] = useState(null);
  const [form, setForm] = useState({ name: '', positionId: '', description: '' });
  const [message, setMessage] = useState({ type: '', text: '' });
  const [busy, setBusy] = useState(false);
  const fileInput = useRef(null);

  const load = useCallback(() => {
    api.get('/api/admin/candidates').then((r) => setCandidates(r.data))
      .catch((err) => setMessage({ type: 'error', text: errorMessage(err) }));
    api.get('/api/admin/positions').then((r) => setPositions(r.data)).catch(() => {});
  }, []);

  useEffect(() => { load(); }, [load]);

  const add = async (e) => {
    e.preventDefault();
    const data = new FormData();
    data.append('name', form.name);
    data.append('positionId', form.positionId);
    data.append('description', form.description);
    const photo = fileInput.current?.files?.[0];
    if (photo) data.append('photo', photo);

    setBusy(true);
    try {
      await api.post('/api/admin/candidates', data);
      setForm({ name: '', positionId: form.positionId, description: '' });
      if (fileInput.current) fileInput.current.value = '';
      setMessage({ type: 'success', text: 'Candidate added.' });
      load();
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    } finally {
      setBusy(false);
    }
  };

  const remove = async (c) => {
    if (!window.confirm(`Delete candidate ${c.name}?`)) return;
    try {
      await api.delete(`/api/admin/candidates/${c.id}`);
      load();
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    }
  };

  return (
    <div>
      <Alert type={message.type}>{message.text}</Alert>
      {positions === null ? null : positions.length === 0 ? (
        <Alert type="info">Add a position first, then add candidates to it.</Alert>
      ) : (
        <form className="card" onSubmit={add}>
          <h2>Add candidate</h2>
          <div className="row">
            <label>Name<input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required /></label>
            <label>Position
              <select value={form.positionId} onChange={(e) => setForm({ ...form, positionId: e.target.value })} required>
                <option value="">Choose…</option>
                {positions.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
              </select>
            </label>
          </div>
          <label>Short description<textarea rows="2" maxLength={500} value={form.description}
                                            onChange={(e) => setForm({ ...form, description: e.target.value })} /></label>
          <label>Photo (JPG, PNG or WEBP, up to 5 MB)<input type="file" accept="image/jpeg,image/png,image/webp" ref={fileInput} /></label>
          <button className="btn" disabled={busy}>{busy ? 'Uploading…' : 'Add candidate'}</button>
        </form>
      )}

      <div className="grid grid-3">
        {candidates.map((c) => (
          <div key={c.id} className="card candidate-card">
            {c.photoUrl ? <img src={photoSrc(c.photoUrl)} alt={c.name} /> : <div className="avatar">{c.name.charAt(0)}</div>}
            <strong>{c.name}</strong>
            <span className="badge badge-blue">{c.positionName}</span>
            {c.description && <span className="muted small">{c.description}</span>}
            <button className="btn btn-small btn-danger" onClick={() => remove(c)}>Delete</button>
          </div>
        ))}
      </div>
    </div>
  );
}
