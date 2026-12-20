import { useCallback, useEffect, useState } from 'react';
import api, { errorMessage } from '../../api.js';
import Alert from '../../components/Alert.jsx';

export default function Positions() {
  const [positions, setPositions] = useState([]);
  const [name, setName] = useState('');
  const [message, setMessage] = useState({ type: '', text: '' });

  const load = useCallback(() => {
    api.get('/api/admin/positions').then((r) => setPositions(r.data))
      .catch((err) => setMessage({ type: 'error', text: errorMessage(err) }));
  }, []);

  useEffect(() => { load(); }, [load]);

  const add = async (e) => {
    e.preventDefault();
    try {
      await api.post('/api/admin/positions', { name });
      setName('');
      setMessage({ type: 'success', text: 'Position added.' });
      load();
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    }
  };

  const remove = async (p) => {
    if (!window.confirm(`Delete "${p.name}" and its ${p.candidateCount} candidate(s)?`)) return;
    try {
      await api.delete(`/api/admin/positions/${p.id}`);
      load();
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    }
  };

  return (
    <div>
      <Alert type={message.type}>{message.text}</Alert>
      <form className="card inline-form" onSubmit={add}>
        <input placeholder="New position, e.g. President" value={name} onChange={(e) => setName(e.target.value)} required />
        <button className="btn">Add position</button>
      </form>
      <div className="card">
        <table>
          <thead><tr><th>Position</th><th>Candidates</th><th></th></tr></thead>
          <tbody>
            {positions.map((p) => (
              <tr key={p.id}>
                <td>{p.name}</td>
                <td>{p.candidateCount}</td>
                <td className="right"><button className="btn btn-small btn-danger" onClick={() => remove(p)}>Delete</button></td>
              </tr>
            ))}
            {positions.length === 0 && <tr><td colSpan="3" className="muted">No positions yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
