import { NavLink } from 'react-router-dom';
import { LayoutDashboard, Users, CreditCard, CalendarCheck, Dumbbell, Package, LogOut, UserCog } from 'lucide-react';
import { useAuth } from '../auth';

const navItems = [
  { section: 'Tổng quan', items: [
    { to: '/', icon: LayoutDashboard, label: 'Dashboard' },
  ]},
  { section: 'Quản lý', items: [
    { to: '/members', icon: Users, label: 'Hội viên' },
    { to: '/plans', icon: Package, label: 'Gói tập' },
    { to: '/payments', icon: CreditCard, label: 'Thanh toán' },
  ]},
  { section: 'Hoạt động', items: [
    { to: '/checkin', icon: CalendarCheck, label: 'Điểm danh' },
    { to: '/equipment', icon: Dumbbell, label: 'Thiết bị' },
    { to: '/coaches', icon: UserCog, label: 'Huấn luyện viên' },
  ]},
];

export default function Sidebar() {
  const { user, logout } = useAuth();

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <div className="logo-icon">G</div>
        <div>
          <h1>TwoT Fitness</h1>
          <span>Quản lý phòng gym</span>
        </div>
      </div>
      <nav className="sidebar-nav">
        {navItems.map(section => (
          <div key={section.section}>
            <div className="nav-section-title">{section.section}</div>
            {section.items.map(item => (
              <NavLink key={item.to} to={item.to} end className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                <item.icon />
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
              <div style={{ fontSize: '0.68rem', color: 'var(--text-muted)' }}>{user.role === 'admin' ? 'Quản trị viên' : 'Nhân viên'}</div>
            </div>
          </div>
        )}
        <button className="nav-item" onClick={logout} style={{ color: 'var(--red)' }}>
          <LogOut /> Đăng xuất
        </button>
      </div>
    </aside>
  );
}
