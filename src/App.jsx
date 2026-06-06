import { useState } from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider, useAuth } from './auth';
import { StoreProvider } from './store';
import Sidebar from './components/Sidebar';
import AnimatedBackground from './components/AnimatedBackground';
import Dashboard from './pages/Dashboard';
import Members from './pages/Members';
import Plans from './pages/Plans';
import Payments from './pages/Payments';
import Checkin from './pages/Checkin';
import Equipment from './pages/Equipment';
import Coaches from './pages/Coaches';
import Login from './pages/Login';
import Register from './pages/Register';

function AuthGate() {
  const { user, loading } = useAuth();
  const [authMode, setAuthMode] = useState('login');

  if (loading) return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: 'var(--bg-primary)' }}>
      <div className="auth-spinner" style={{ width: 48, height: 48, borderWidth: 4, borderColor: 'rgba(108,92,231,0.2)', borderTopColor: '#6c5ce7' }} />
    </div>
  );

  if (!user) {
    return authMode === 'login'
      ? <Login onSwitch={() => setAuthMode('register')} />
      : <Register onSwitch={() => setAuthMode('login')} />;
  }

  return (
    <StoreProvider>
      <BrowserRouter>
        <div className="app-layout">
          <AnimatedBackground />
          <Sidebar />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/members" element={<Members />} />
              <Route path="/plans" element={<Plans />} />
              <Route path="/payments" element={<Payments />} />
              <Route path="/checkin" element={<Checkin />} />
              <Route path="/equipment" element={<Equipment />} />
              <Route path="/coaches" element={<Coaches />} />
            </Routes>
          </main>
        </div>
      </BrowserRouter>
    </StoreProvider>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <AuthGate />
    </AuthProvider>
  );
}
