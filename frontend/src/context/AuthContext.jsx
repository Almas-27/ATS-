import React, { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/services';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('ats_token'));
  const [user, setUser] = useState(() => {
    try {
      const raw = localStorage.getItem('ats_user');
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });
  const [loading, setLoading] = useState(Boolean(token && !user));

  useEffect(() => {
    if (!token) {
      setLoading(false);
      return;
    }
    authApi
      .me()
      .then((profile) => {
        setUser(profile);
        localStorage.setItem('ats_user', JSON.stringify(profile));
      })
      .catch(() => {
        clearSession();
      })
      .finally(() => setLoading(false));
  }, [token]);

  const persistSession = (authResponse) => {
    localStorage.setItem('ats_token', authResponse.accessToken);
    localStorage.setItem('ats_user', JSON.stringify(authResponse.user));
    setToken(authResponse.accessToken);
    setUser(authResponse.user);
    return authResponse.user;
  };

  const clearSession = () => {
    localStorage.removeItem('ats_token');
    localStorage.removeItem('ats_user');
    setToken(null);
    setUser(null);
  };

  const login = async (credentials) => {
    const data = await authApi.login(credentials);
    return persistSession(data);
  };

  const register = async (payload) => {
    const data = await authApi.register(payload);
    return persistSession(data);
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch {
      // Clear local session regardless of server response
    } finally {
      clearSession();
    }
  };

  const getHomePath = (role = user?.role) => {
    if (role === 'ADMIN') return '/admin';
    if (role === 'RECRUITER') return '/recruiter';
    if (role === 'CANDIDATE') return '/candidate';
    return '/login';
  };

  return (
    <AuthContext.Provider value={{ token, user, loading, login, register, logout, getHomePath }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
