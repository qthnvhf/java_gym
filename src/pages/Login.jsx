import { useState } from 'react';
import { useAuth } from '../auth';
import { Eye, EyeOff, Dumbbell, Mail, Lock, User, ArrowRight } from 'lucide-react';

export default function Login({ onSwitch }) {
  const { login } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPw, setShowPw] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    setError('');
    if (!email || !password) { setError('Vui lòng điền đầy đủ thông tin!'); return; }
    setLoading(true);
    setTimeout(() => {
      const result = login(email, password);
      if (!result.success) setError(result.message);
      setLoading(false);
    }, 800);
  };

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
          <h2 className="auth-hero-title">Quản lý phòng gym<br /><span>thông minh & hiện đại</span></h2>
          <p className="auth-hero-desc">Hệ thống quản lý toàn diện giúp bạn kiểm soát hội viên, doanh thu và thiết bị một cách dễ dàng.</p>
          <div className="auth-features">
            <div className="auth-feature"><span className="auth-feature-dot" /> Quản lý hội viên</div>
            <div className="auth-feature"><span className="auth-feature-dot" /> Theo dõi doanh thu</div>
            <div className="auth-feature"><span className="auth-feature-dot" /> Điểm danh tự động</div>
            <div className="auth-feature"><span className="auth-feature-dot" /> Báo cáo thống kê</div>
          </div>
        </div>

        <div className="auth-card">
          <div className="auth-card-header">
            <h3>Đăng nhập</h3>
            <p>Chào mừng bạn quay lại! 👋</p>
          </div>

          <form onSubmit={handleSubmit} className="auth-form">
            {error && <div className="auth-error">{error}</div>}

            <div className="auth-field">
              <label>Email hoặc SĐT</label>
              <div className="auth-input-wrap">
                <Mail size={18} />
                <input type="text" placeholder="email@example.com hoặc 0901234567" value={email} onChange={e => setEmail(e.target.value)} />
              </div>
            </div>

            <div className="auth-field">
              <label>Mật khẩu</label>
              <div className="auth-input-wrap">
                <Lock size={18} />
                <input type={showPw ? 'text' : 'password'} placeholder="Nhập mật khẩu" value={password} onChange={e => setPassword(e.target.value)} />
                <button type="button" className="auth-eye" onClick={() => setShowPw(!showPw)}>
                  {showPw ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
            </div>

            <div className="auth-options">
              <label className="auth-checkbox">
                <input type="checkbox" defaultChecked />
                <span>Ghi nhớ đăng nhập</span>
              </label>
              <a href="#" className="auth-forgot">Quên mật khẩu?</a>
            </div>

            <button type="submit" className="auth-submit" disabled={loading}>
              {loading ? <span className="auth-spinner" /> : <><span>Đăng nhập</span> <ArrowRight size={18} /></>}
            </button>

            <div className="auth-demo-info">
              <p>🔑 Tài khoản demo: <strong>admin@gympro.vn</strong> / <strong>admin123</strong></p>
            </div>
          </form>

          <div className="auth-footer">
            Chưa có tài khoản? <button onClick={onSwitch}>Đăng ký tại đây</button>
          </div>
        </div>
      </div>
    </div>
  );
}
