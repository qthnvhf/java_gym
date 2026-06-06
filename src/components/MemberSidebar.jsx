import { NavLink } from 'react-router-dom';
import { LayoutDashboard, User, CreditCard, CalendarCheck, Dumbbell, Clock, Package, LogOut } from 'lucide-react';
import { useAuth } from '../auth';

const navItems = [
  { section: 'Tổng quan', items: [
    { to: '/', icon: LayoutDashboard, label: 'Trang chủ' },
  ]},
  { section: 'Tài khoản', items: [
    { to: '/profile', icon: User, label: 'Hồ sơ cá nhân' },
    { to: '/my-plan', icon: Package, label: 'Gói tập của tôi' },
  ]},
  { section: 'Hoạt động', items: [
    { to: '/my-checkins', icon: CalendarCheck, label: 'Lịch sử điểm danh' },
    { to: '/my-payments', icon: CreditCard, label: 'Lịch sử thanh toán' },
    { to: '/schedule', icon: Clock, label: 'Lịch tập luyện' },
  ]},
];

export default function MemberSidebar() {
  const { user, logout } = useAuth();

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <div className="logo-icon">G</div>
        <div>
          <h1>TwoT Fitness</h1>
          <span>Cổng hội viên</span>
        </div>
      </div>
      <nav className="sidebar-nav">
        {navItems.map(section => (
          <div key={section.section}>
            <div className="nav-section-title">{section.section}</div>
            {section.items.map(item => (
              <NavLink key={item.to} to={item.to} end className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                <item.icon size={18} />
                {item.label}
              </NavLink>
            ))}
          </div>
        ))}
      </nav>
      <div style={{ padding: '12px', borderTop: '1px solid var(--border)' }}>
        {user && (
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, padding: '8px 14px', marginBottom: 8 }}>
            <div className="member-avatar" style={{ background: user.avatar || '#6c5ce7', color: '#fff', width: 32, height: 32, fontSize: '0.7rem' }}>
              {user.fullName?.charAt(0) || 'U'}
            </div>
            <div>
              <div style={{ fontSize: '0.82rem', fontWeight: 600 }}>{user.fullName}</div>
              <div style={{ fontSize: '0.68rem', color: 'var(--text-muted)' }}>Hội viên</div>
            </div>
          </div>
        )}
        <button className="nav-item" onClick={logout} style={{ color: 'var(--red)' }}>
          <LogOut size={18} /> Đăng xuất
        </button>
      </div>
    </aside>
  );
}
