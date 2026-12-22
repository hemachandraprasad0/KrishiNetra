import React, { createContext, useContext, useState } from 'react';
import { User } from '../types';

type AuthContextType = {
  user: User | null;
  login: (user: User) => void;
  logout: () => void;
  updateUser: (user: User) => void;
};

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(() => {
    const raw = localStorage.getItem('kn_user');
    return raw ? JSON.parse(raw) : null;
  });

  const login = (u: User) => {
    setUser(u);
    localStorage.setItem('kn_user', JSON.stringify(u));
    localStorage.setItem('kn_lang', u.language || 'en');
  };

  const logout = () => {
    setUser(null);
    localStorage.removeItem('kn_user');
  };

  const updateUser = (u: User) => {
    setUser(u);
    localStorage.setItem('kn_user', JSON.stringify(u));
  };

  return <AuthContext.Provider value={{ user, login, logout, updateUser }}>{children}</AuthContext.Provider>;
};

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
