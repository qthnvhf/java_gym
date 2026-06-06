import { useState } from 'react';
import { LogIn, Clock } from 'lucide-react';
import { useStore } from '../store';
import TopBar from '../components/TopBar';
import { PageTransition } from '../components/AnimationWrappers';

export default function Checkin() {
  const { members, checkins, addCheckin } = useStore();
  const [input, setInput] = useState('');
  const [msg, setMsg] = useState(null);

  const handleCheckin = () => {
    if (!input.trim()) return;
    const member = members.find(m => m.phone === input.trim() || m.name.toLowerCase().includes(input.toLowerCase()));
    if (!member) {
      setMsg({ type: 'error', text: 'Không tìm thấy hội viên!' });
    } else if (member.status !== 'active') {
      setMsg({ type: 'error', text: `Hội viên ${member.name} chưa kích hoạt hoặc đã hết hạn!` });
    } else {
      addCheckin(member.id);
      setMsg({ type: 'success', text: `✅ ${member.name} đã check-in thành công!` });
    }
    setInput('');
    setTimeout(() => setMsg(null), 3000);
  };

  return (
    <>
      <TopBar title="Điểm danh" subtitle="Check-in hội viên" />
      <PageTransition><div className="page-content">
        <div className="checkin-hero">
          <h2>🏋️ Check-in Phòng Gym</h2>
          <p>Nhập tên hoặc số điện thoại hội viên để điểm danh</p>
          <div className="checkin-input-group">
            <input
              placeholder="Tên hoặc SĐT hội viên..."
              value={input}
              onChange={e => setInput(e.target.value)}
              onKeyDown={e => e.key === 'Enter' && handleCheckin()}
            />
            <button className="btn btn-primary" onClick={handleCheckin} style={{ padding: '14px 28px' }}>
              <LogIn size={18} /> Check-in
            </button>
          </div>
          {msg && (
            <div style={{
              marginTop: 16,
              padding: '10px 20px',
              borderRadius: 'var(--radius)',
              background: msg.type === 'success' ? 'var(--green-glow)' : 'var(--red-glow)',
              color: msg.type === 'success' ? 'var(--green)' : 'var(--red)',
              fontWeight: 600,
              fontSize: '0.9rem',
              display: 'inline-block',
              animation: 'successPop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1)',
            }}>
              {msg.text}
            </div>
          )}
        </div>

        <div className="panel">
          <div className="panel-header">
            <h3>📋 Đã check-in hôm nay ({checkins.length})</h3>
          </div>
          <div className="panel-body">
            <div className="checkin-grid">
              {checkins.map(c => (
                <div key={c.id} className="checkin-card">
                  <div className="member-avatar" style={{ background: c.avatar, color: '#fff' }}>{c.memberName.charAt(0)}</div>
                  <div>
                    <div style={{ fontWeight: 600 }}>{c.memberName}</div>
                    <div className="time">
                      <Clock size={12} style={{ display: 'inline', verticalAlign: 'middle', marginRight: 4 }} />
                      {new Date(c.time).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div></PageTransition>
    </>
  );
}
