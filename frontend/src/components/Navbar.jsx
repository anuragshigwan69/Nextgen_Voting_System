import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth.jsx';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="navbar">
      <Link to="/" className="brand">🗳️ NextGen Voting</Link>
      <nav>
        {!user && (
          <>
            <Link to="/login">Student login</Link>
            <Link to="/register">Register</Link>
            <Link to="/admin/login">Admin</Link>
          </>
        )}
        {user?.role === 'STUDENT' && <Link to="/student">My ballot</Link>}
        {user?.role === 'ADMIN' && <Link to="/admin">Dashboard</Link>}
        {user && (
          <>
            <span className="muted">Hi, {user.name}</span>
            <button className="btn btn-small btn-outline" onClick={handleLogout}>Log out</button>
          </>
        )}
      </nav>
    </header>
  );
}
