import { useState } from 'react';
import { Dumbbell, Mail, Phone, User, ArrowRight, CalendarDays, CheckCircle, ChevronLeft, Lock, Eye, EyeOff } from 'lucide-react';

const MEMBERS_KEY = 'gympro_pending_members';
const USERS_KEY = 'gympro_users';

function getPendingMembers() {
  const data = localStorage.getItem(MEMBERS_KEY);
  return data ? JSON.parse(data) : [];
}

function savePendingMember(member) {
  const members = getPendingMembers();
  members.push(member);
  localStorage.setItem(MEMBERS_KEY, JSON.stringify(members));
}

function getUsers() {
  const data = localStorage.getItem(USERS_KEY);
  if (!data) return [];
  return JSON.parse(data);
}

function saveUser(user) {
  const users = getUsers();
  users.push(user);
  localStorage.setItem(USERS_KEY, JSON.stringify(users));
}

const plans = [
  { name: '1 Tháng', price: 300000, duration: 1, color: '#00cec9' },
  { name: '3 Tháng', price: 800000, duration: 3, color: '#6c5ce7' },
  { name: '6 Tháng', price: 1400000, duration: 6, color: '#ffa502' },
];

export default function Register({ onSwitch }) {
  const [form, setForm] = useState({
    fullName: '', email: '', phone: '', password: '', confirmPassword: '',
    gender: 'male', birthDate: '', plan: '1 Tháng', note: ''
  });
  const [showPw, setShowPw] = useState(false);
  const [showPw2, setShowPw2] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  const set = (k, v) => setForm(p => ({ ...p, [k]: v }));

  const handleSubmit = (e) => {
    e.preventDefault();
    setError('');

    // Validate required fields
    if (!form.fullName || !form.phone) {
      setError('Vui lòng nhập họ tên và số điện thoại!');
      return;
    }
    if (form.phone.length < 10) {
      setError('Số điện thoại không hợp lệ!');
      return;
    }
    if (!form.password) {
      setError('Vui lòng nhập mật khẩu!');
      return;
    }
    if (form.password.length < 6) {
      setError('Mật khẩu phải có ít nhất 6 ký tự!');
      return;
    }
    if (form.password !== form.confirmPassword) {
      setError('Mật khẩu xác nhận không khớp!');
      return;
    }

    // Check if email already exists (if email provided)
    if (form.email) {
      const existingUsers = getUsers();
      if (existingUsers.find(u => u.email === form.email)) {
        setError('Email này đã được sử dụng!');
        return;
      }
    }

    // Check if phone already exists
    const existingMembers = getPendingMembers();
    if (existingMembers.find(m => m.phone === form.phone)) {
      setError('Số điện thoại này đã được đăng ký!');
      return;
    }

    setLoading(true);
    setTimeout(() => {
      const today = new Date();
      const selectedPlan = plans.find(p => p.name === form.plan);
      const expiry = new Date(today);
      expiry.setMonth(expiry.getMonth() + selectedPlan.duration);
      const odId = Date.now();
      const avatarColor = `hsl(${Math.random() * 360}, 60%, 50%)`;

      // 1. Create member data (for store/members list)
      const newMember = {
        id: odId,
        name: form.fullName,
        email: form.email || '',
        phone: form.phone,
        gender: form.gender,
        birthDate: form.birthDate,
        plan: form.plan,
        note: form.note,
        status: 'pending',
        joinDate: today.toISOString().split('T')[0],
        expiry: expiry.toISOString().split('T')[0],
        avatar: avatarColor,
      };
      savePendingMember(newMember);

      // 2. Create user account (for auth/login)
      const newUser = {
        id: odId,
        fullName: form.fullName,
        email: form.email || form.phone, // Use phone as fallback login
        password: form.password,
        phone: form.phone,
        role: 'member',
        avatar: avatarColor,
        createdAt: today.toISOString().split('T')[0],
      };
      saveUser(newUser);

      setLoading(false);
      setSuccess(true);
    }, 1000);
  };

  if (success) {
    return (
      <div className="auth-page">
        <div className="auth-bg">
          <div className="auth-orb auth-orb-1" />
          <div className="auth-orb auth-orb-2" />
          <div className="auth-orb auth-orb-3" />
          <div className="auth-grid-lines" />
        </div>
        <div style={{ position: 'relative', zIndex: 1, textAlign: 'center', maxWidth: 480, padding: 40, animation: 'slideUp 0.6s ease' }}>
          <div style={{ width: 80, height: 80, borderRadius: '50%', background: 'var(--green-glow)', display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 24px', animation: 'statusPulse 2s ease infinite' }}>
            <CheckCircle size={40} style={{ color: 'var(--green)' }} />
          </div>
          <h2 style={{ fontSize: '1.8rem', fontWeight: 800, marginBottom: 12 }}>Đăng ký thành công! 🎉</h2>
          <p style={{ color: 'var(--text-secondary)', fontSize: '1rem', lineHeight: 1.7, marginBottom: 8 }}>
            Chào mừng <strong style={{ color: 'var(--accent-light)' }}>{form.fullName}</strong> đến với TwoT Fitness!
          </p>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: 32 }}>
            Tài khoản đã được tạo. Bạn có thể đăng nhập bằng {form.email ? 'email' : 'số điện thoại'} và mật khẩu đã đăng ký.
          </p>
          <div style={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 'var(--radius-lg)', padding: 20, marginBottom: 28, textAlign: 'left' }}>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, fontSize: '0.85rem' }}>
              <div><span style={{ color: 'var(--text-muted)' }}>Gói tập:</span> <strong>{form.plan}</strong></div>
              <div><span style={{ color: 'var(--text-muted)' }}>SĐT:</span> <strong>{form.phone}</strong></div>
              <div><span style={{ color: 'var(--text-muted)' }}>Đăng nhập:</span> <strong style={{ color: 'var(--accent-light)' }}>{form.email || form.phone}</strong></div>
              <div><span style={{ color: 'var(--text-muted)' }}>Ngày ĐK:</span> <strong>{new Date().toLocaleDateString('vi-VN')}</strong></div>
            </div>
          </div>
          <button className="auth-submit" onClick={onSwitch} style={{ maxWidth: 280, margin: '0 auto' }}>
            <span>Đăng nhập ngay</span> <ArrowRight size={18} />
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="auth-page">
      <div className="auth-bg">
        <div className="auth-orb auth-orb-1" />
        <div className="auth-orb auth-orb-2" />
        <div className="auth-orb auth-orb-3" />
        <div className="auth-grid-lines" />
      </div>

      <div className="auth-container">
        <div className="auth-left">
          <div className="auth-brand">
            <div className="auth-logo-icon"><Dumbbell size={28} /></div>
            <h1>TwoT Fitness</h1>
          </div>
          <h2 className="auth-hero-title">Đăng ký hội viên<br /><span>bắt đầu hành trình</span></h2>
          <p className="auth-hero-desc">Điền thông tin để trở thành hội viên TwoT Fitness. Sau khi đăng ký, bạn có thể đăng nhập ngay vào hệ thống.</p>
          <div className="auth-features">
            <div className="auth-feature"><span className="auth-feature-dot" />Đăng ký nhanh chóng</div>
            <div className="auth-feature"><span className="auth-feature-dot" />Chọn gói tập phù hợp</div>
            <div className="auth-feature"><span className="auth-feature-dot" />Huấn luyện viên chuyên nghiệp</div>
            <div className="auth-feature"><span className="auth-feature-dot" />Cơ sở vật chất hiện đại</div>
          </div>
        </div>

        <div className="auth-card" style={{ width: 480 }}>
          <div className="auth-card-header">
            <h3>Đăng ký hội viên</h3>
            <p>Tham gia cùng hàng trăm thành viên! 💪</p>
          </div>

          <form onSubmit={handleSubmit} className="auth-form">
            {error && <div className="auth-error">{error}</div>}

            <div className="auth-field">
              <label>Họ và tên *</label>
              <div className="auth-input-wrap">
                <User size={18} />
                <input type="text" placeholder="Nguyễn Văn A" value={form.fullName} onChange={e => set('fullName', e.target.value)} />
              </div>
            </div>

            <div className="auth-field">
              <label>Số điện thoại *</label>
              <div className="auth-input-wrap">
                <Phone size={18} />
                <input type="tel" placeholder="0901234567" value={form.phone} onChange={e => set('phone', e.target.value)} />
              </div>
            </div>

            <div className="auth-field">
              <label>Email</label>
              <div className="auth-input-wrap">
                <Mail size={18} />
                <input type="email" placeholder="email@example.com" value={form.email} onChange={e => set('email', e.target.value)} />
              </div>
            </div>

            <div className="auth-field">
              <label>Mật khẩu *</label>
              <div className="auth-input-wrap">
                <Lock size={18} />
                <input type={showPw ? 'text' : 'password'} placeholder="Ít nhất 6 ký tự" value={form.password} onChange={e => set('password', e.target.value)} />
                <button type="button" className="auth-eye" onClick={() => setShowPw(!showPw)}>
                  {showPw ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            <div className="auth-field">
              <label>Xác nhận mật khẩu *</label>
              <div className="auth-input-wrap">
                <Lock size={18} />
                <input type={showPw2 ? 'text' : 'password'} placeholder="Nhập lại mật khẩu" value={form.confirmPassword} onChange={e => set('confirmPassword', e.target.value)} />
                <button type="button" className="auth-eye" onClick={() => setShowPw2(!showPw2)}>
                  {showPw2 ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            {/* Password strength indicator */}
            {form.password && (
              <div style={{ marginBottom: 16, animation: 'authFieldSlide 0.3s ease' }}>
                <div style={{ display: 'flex', gap: 4, marginBottom: 4 }}>
                  {[1,2,3,4].map(level => (
                    <div key={level} style={{
                      flex: 1, height: 3, borderRadius: 2,
                      background: form.password.length >= level * 3
                        ? level <= 1 ? 'var(--red)' : level <= 2 ? 'var(--orange)' : 'var(--green)'
                        : 'var(--border)',
                      transition: 'background 0.3s ease',
                    }} />
                  ))}
                </div>
                <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>
                  {form.password.length < 6 ? '⚠️ Quá ngắn' : form.password.length < 9 ? '🔒 Trung bình' : '🔐 Mạnh'}
                </div>
              </div>
            )}

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 14 }}>
              <div className="auth-field">
                <label>Giới tính</label>
                <div className="auth-input-wrap">
                  <User size={18} />
                  <select style={{ flex: 1, background: 'none', border: 'none', outline: 'none', color: 'var(--text-primary)', fontFamily: 'var(--font)', fontSize: '0.9rem' }} value={form.gender} onChange={e => set('gender', e.target.value)}>
                    <option value="male" style={{ background: 'var(--bg-secondary)' }}>Nam</option>
                    <option value="female" style={{ background: 'var(--bg-secondary)' }}>Nữ</option>
                  </select>
                </div>
              </div>
              <div className="auth-field">
                <label>Ngày sinh</label>
                <div className="auth-input-wrap">
                  <CalendarDays size={18} />
                  <input type="date" style={{ flex: 1, background: 'none', border: 'none', outline: 'none', color: 'var(--text-primary)', fontFamily: 'var(--font)', fontSize: '0.9rem' }} value={form.birthDate} onChange={e => set('birthDate', e.target.value)} />
                </div>
              </div>
            </div>

            <div className="auth-field">
              <label>Chọn gói tập</label>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 10 }}>
                {plans.map(p => (
                  <button type="button" key={p.name} onClick={() => set('plan', p.name)}
                    style={{
                      padding: '14px 10px', borderRadius: 'var(--radius)', border: `2px solid ${form.plan === p.name ? p.color : 'var(--border)'}`,
                      background: form.plan === p.name ? `${p.color}15` : 'var(--bg-secondary)',
                      cursor: 'pointer', transition: 'all 0.3s ease', textAlign: 'center',
                    }}>
                    <div style={{ fontWeight: 700, fontSize: '0.9rem', color: form.plan === p.name ? p.color : 'var(--text-primary)', marginBottom: 2 }}>{p.name}</div>
                    <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>{p.price.toLocaleString('vi-VN')}đ/{p.duration}T</div>
                  </button>
                ))}
              </div>
            </div>

            <div className="auth-field">
              <label>Ghi chú (tuỳ chọn)</label>
              <div className="auth-input-wrap" style={{ alignItems: 'flex-start' }}>
                <textarea placeholder="Mục tiêu tập luyện, tình trạng sức khỏe..." rows={2}
                  style={{ flex: 1, background: 'none', border: 'none', outline: 'none', color: 'var(--text-primary)', fontFamily: 'var(--font)', fontSize: '0.9rem', resize: 'none' }}
                  value={form.note} onChange={e => set('note', e.target.value)} />
              </div>
            </div>

            <button type="submit" className="auth-submit" disabled={loading}>
              {loading ? <span className="auth-spinner" /> : <><span>Đăng ký hội viên</span> <ArrowRight size={18} /></>}
            </button>
          </form>

          <div className="auth-footer">
            Quản trị viên? <button onClick={onSwitch}>Đăng nhập tại đây</button>
          </div>
        </div>
      </div>
    </div>
  );
}
