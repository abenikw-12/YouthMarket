import { createContext, useContext, useState } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('ym_user');
    return saved ? JSON.parse(saved) : null;
  });

  const saveSession = (authData) => {
    localStorage.setItem('ym_access_token', authData.accessToken);
    localStorage.setItem('ym_refresh_token', authData.refreshToken);
    localStorage.setItem('ym_user', JSON.stringify(authData.user));
    setUser(authData.user);
  };

  const login = async (email, password) => {
    const res = await api.post('/auth/login', { email, password });
    saveSession(res.data.data);
    return res.data.data.user;
  };

  const registerCustomer = async (payload) => {
    const res = await api.post('/auth/register', payload);
    saveSession(res.data.data);
    return res.data.data.user;
  };

  const registerSeller = async (payload) => {
    const res = await api.post('/auth/register/seller', payload);
    saveSession(res.data.data);
    return res.data.data.user;
  };

  const logout = () => {
    localStorage.removeItem('ym_access_token');
    localStorage.removeItem('ym_refresh_token');
    localStorage.removeItem('ym_user');
    setUser(null);
  };

  const hasRole = (role) => user?.roles?.includes(role) ?? false;

  return (
    <AuthContext.Provider value={{ user, login, registerCustomer, registerSeller, logout, hasRole }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
