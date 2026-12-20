import { useState } from 'react';
import Overview from './Overview.jsx';
import Positions from './Positions.jsx';
import Candidates from './Candidates.jsx';
import Students from './Students.jsx';
import Results from './Results.jsx';

const TABS = [
  { id: 'overview', label: 'Overview', component: Overview },
  { id: 'positions', label: 'Positions', component: Positions },
  { id: 'candidates', label: 'Candidates', component: Candidates },
  { id: 'students', label: 'Students', component: Students },
  { id: 'results', label: 'Results', component: Results },
];

export default function AdminDashboard() {
  const [tab, setTab] = useState('overview');
  const Active = TABS.find((t) => t.id === tab).component;

  return (
    <div>
      <h1>Admin dashboard</h1>
      <div className="tabs">
        {TABS.map((t) => (
          <button key={t.id} className={`tab ${tab === t.id ? 'tab-active' : ''}`} onClick={() => setTab(t.id)}>
            {t.label}
          </button>
        ))}
      </div>
      <Active />
    </div>
  );
}
