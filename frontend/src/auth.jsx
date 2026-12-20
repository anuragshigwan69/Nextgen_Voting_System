import { createContext, useContext, useState } from 'react';

const AuthContext = createContext(null);

/** Keeps the logged-in user (token, role, name) in memory and in localStorage. */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('user');
    return saved ? JSON.parse(saved) : null;
  });

  const login = ({ token, role, name }) => {
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify({ role, name }));
    setUser({ role, name });
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
