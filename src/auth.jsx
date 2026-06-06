import { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext();
export const useAuth = () => useContext(AuthContext);

const STORAGE_KEY = 'gympro_users';
const SESSION_KEY = 'gympro_session';

function getUsers() {
  const data = localStorage.getItem(STORAGE_KEY);
  if (!data) {
    const defaults = [
      { id: 1, fullName: 'Admin TwoT Fitness', email: 'admin@gympro.vn', password: 'admin123', role: 'admin', avatar: '#6c5ce7', createdAt: '2026-01-01' }
    ];
    localStorage.setItem(STORAGE_KEY, JSON.stringify(defaults));
    return defaults;
  }
  return JSON.parse(data);
}

function saveUsers(users) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(users));
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const session = localStorage.getItem(SESSION_KEY);
    if (session) {
      const parsed = JSON.parse(session);
      const users = getUsers();
      const found = users.find(u => u.id === parsed.id);
      if (found) setUser(found);
    }
    setLoading(false);
  }, []);

  const login = (email, password) => {
    const users = getUsers();
    const found = users.find(u => (u.email === email || u.phone === email) && u.password === password);
    if (!found) return { success: false, message: 'Email/SĐT hoặc mật khẩu không đúng!' };
    setUser(found);
    localStorage.setItem(SESSION_KEY, JSON.stringify({ id: found.id }));
    return { success: true };
  };

  const register = (fullName, email, password) => {
    const users = getUsers();
    if (users.find(u => u.email === email)) return { success: false, message: 'Email đã được sử dụng!' };
    const newUser = {
      id: Date.now(),
      fullName,
      email,
      password,
      role: 'staff',
      avatar: `hsl(${Math.random() * 360}, 60%, 50%)`,
      createdAt: new Date().toISOString().split('T')[0],
    };
    users.push(newUser);
    saveUsers(users);
    setUser(newUser);
    localStorage.setItem(SESSION_KEY, JSON.stringify({ id: newUser.id }));
    return { success: true };
  };

  const logout = () => {
    setUser(null);
    localStorage.removeItem(SESSION_KEY);
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}
