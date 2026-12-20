import { useCallback, useEffect, useState } from 'react';
import api, { errorMessage } from '../../api.js';
import Alert from '../../components/Alert.jsx';

const EMPTY = { name: '', zprn: '', email: '', className: '', division: '', password: '' };

export default function Students() {
  const [students, setStudents] = useState([]);
  const [filter, setFilter] = useState({ className: '', division: '' });
  const [form, setForm] = useState(EMPTY);
  const [showForm, setShowForm] = useState(false);
  const [message, setMessage] = useState({ type: '', text: '' });

  const load = useCallback((f = { className: '', division: '' }) => {
    api.get('/api/admin/students', { params: f }).then((r) => setStudents(r.data))
      .catch((err) => setMessage({ type: 'error', text: errorMessage(err) }));
  }, []);

  useEffect(() => { load(); }, [load]);

  const applyFilter = (e) => {
    e.preventDefault();
    load(filter);
  };

  const add = async (e) => {
    e.preventDefault();
    try {
      await api.post('/api/admin/students', form);
      setForm(EMPTY);
      setShowForm(false);
      setMessage({ type: 'success', text: 'Student added. They can log in with their ZPRN and this password.' });
      load(filter);
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    }
  };

  const remove = async (s) => {
    if (!window.confirm(`Delete ${s.name} (${s.zprn})? Their votes are deleted too.`)) return;
    try {
      await api.delete(`/api/admin/students/${s.id}`);
      load(filter);
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    }
  };

  const removeClass = async () => {
    if (!filter.className || !filter.division) {
      setMessage({ type: 'error', text: 'Enter a class and division in the filter first.' });
      return;
    }
    if (!window.confirm(`Delete ALL students in ${filter.className} ${filter.division}? This cannot be undone.`)) return;
    try {
      const { data } = await api.delete('/api/admin/students', { params: filter });
      setMessage({ type: 'success', text: `Deleted ${data.deleted} student(s).` });
      load(filter);
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) });
    }
  };

  const update = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  return (
    <div>
      <Alert type={message.type}>{message.text}</Alert>

      <form className="card inline-form" onSubmit={applyFilter}>
        <input placeholder="Class, e.g. TE" value={filter.className} onChange={(e) => setFilter({ ...filter, className: e.target.value })} />
        <input placeholder="Division, e.g. A" value={filter.division} onChange={(e) => setFilter({ ...filter, division: e.target.value })} />
        <button className="btn">Filter</button>
        <button type="button" className="btn btn-outline" onClick={() => { setFilter({ className: '', division: '' }); load(); }}>Show all</button>
        <button type="button" className="btn btn-danger" onClick={removeClass}>Remove this class</button>
        <button type="button" className="btn btn-outline" onClick={() => setShowForm(!showForm)}>{showForm ? 'Cancel' : '+ Add student'}</button>
      </form>

      {showForm && (
        <form className="card" onSubmit={add}>
          <h2>Add student</h2>
          <div className="row">
            <label>Name<input name="name" value={form.name} onChange={update} required /></label>
            <label>ZPRN<input name="zprn" value={form.zprn} onChange={update} required /></label>
          </div>
          <div className="row">
            <label>Email<input type="email" name="email" value={form.email} onChange={update} required /></label>
            <label>Class<input name="className" value={form.className} onChange={update} required /></label>
            <label>Division<input name="division" value={form.division} onChange={update} required /></label>
          </div>
          <label>Initial password<input type="password" name="password" minLength={8} value={form.password} onChange={update} required /></label>
          <button className="btn">Save student</button>
        </form>
      )}

      <div className="card">
        <p className="muted">{students.length} student(s)</p>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Name</th><th>ZPRN</th><th>Email</th><th>Class</th><th>Verified</th><th></th></tr></thead>
            <tbody>
              {students.map((s) => (
                <tr key={s.id}>
                  <td>{s.name}</td>
                  <td>{s.zprn}</td>
                  <td>{s.email}</td>
                  <td>{s.className} {s.division}</td>
                  <td>{s.verified ? '✓' : '—'}</td>
                  <td className="right"><button className="btn btn-small btn-danger" onClick={() => remove(s)}>Delete</button></td>
                </tr>
              ))}
              {students.length === 0 && <tr><td colSpan="6" className="muted">No students found.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
