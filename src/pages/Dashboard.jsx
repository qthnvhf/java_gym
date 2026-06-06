import { useEffect, useState } from 'react';
import { Users, CreditCard, CalendarCheck, TrendingUp, UserPlus, DollarSign, LogIn } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, AreaChart, Area } from 'recharts';
import { useStore } from '../store';
import TopBar from '../components/TopBar';
import { useCounter } from '../hooks/useAnimations';
import { PageTransition } from '../components/AnimationWrappers';

const revenueData = [
  { month: 'T1', revenue: 4500000 },
  { month: 'T2', revenue: 5200000 },
  { month: 'T3', revenue: 7800000 },
  { month: 'T4', revenue: 6300000 },
  { month: 'T5', revenue: 8100000 },
];

const memberData = [
  { month: 'T1', members: 45 },
  { month: 'T2', members: 52 },
  { month: 'T3', members: 68 },
  { month: 'T4', members: 75 },
  { month: 'T5', members: 82 },
];

const CustomTooltip = ({ active, payload, label }) => {
  if (!active || !payload?.length) return null;
  return (
    <div style={{ background: '#1a1a2e', border: '1px solid rgba(255,255,255,0.1)', borderRadius: 8, padding: '10px 14px', fontSize: '0.8rem' }}>
      <p style={{ color: '#8888a0', marginBottom: 4 }}>{label}</p>
      <p style={{ fontWeight: 700 }}>{Number(payload[0].value).toLocaleString('vi-VN')} {payload[0].name === 'revenue' ? 'đ' : ''}</p>
    </div>
  );
};

// Animated stat card with counter
function AnimatedStatCard({ icon: Icon, value, label, trend, trendDir, color, delay }) {
  const [visible, setVisible] = useState(false);
  const numericValue = typeof value === 'number' ? value : parseFloat(value) || 0;
  const animatedValue = useCounter(numericValue, 1500, visible);

  useEffect(() => {
    const timer = setTimeout(() => setVisible(true), delay);
    return () => clearTimeout(timer);
  }, [delay]);

  const displayValue = typeof value === 'string' && value.includes('M')
    ? `${(animatedValue / 10).toFixed(1)}M`
    : typeof value === 'string' && value.includes('%')
      ? `${animatedValue}%`
      : animatedValue;

  return (
    <div className={`stat-card ${color} tilt-card`}>
      <div className="stat-card-header">
        <div className="stat-card-icon"><Icon size={20} /></div>
        <span className={`stat-card-trend ${trendDir}`}>{trend}</span>
      </div>
      <div className="stat-card-value">{visible ? displayValue : '—'}</div>
      <div className="stat-card-label">{label}</div>
    </div>
  );
}

export default function Dashboard() {
  const { members, payments, checkins } = useStore();
  const activeMembers = members.filter(m => m.status === 'active').length;
  const totalRevenue = payments.reduce((s, p) => s + p.amount, 0);
  const todayCheckins = checkins.length;

  const activities = [
    { type: 'checkin', text: <><strong>Lê Hoàng Cường</strong> đã check-in</>, time: '15 phút trước' },
    { type: 'register', text: <><strong>Đặng Thanh Giang</strong> đăng ký gói Basic</>, time: '1 giờ trước' },
    { type: 'payment', text: <><strong>Bùi Văn Hải</strong> thanh toán 900,000đ</>, time: '2 giờ trước' },
    { type: 'checkin', text: <><strong>Hoàng Thị Em</strong> đã check-in</>, time: '3 giờ trước' },
    { type: 'payment', text: <><strong>Võ Quốc Phong</strong> gia hạn gói VIP</>, time: '5 giờ trước' },
  ];

  return (
    <>
      <TopBar title="Dashboard" subtitle="Tổng quan hoạt động phòng gym" />
      <PageTransition>
        <div className="page-content">
          <div className="stats-grid">
            <AnimatedStatCard icon={Users} value={activeMembers} label="Hội viên đang hoạt động" trend="+12%" trendDir="up" color="purple" delay={100} />
            <AnimatedStatCard icon={CreditCard} value={Math.round(totalRevenue / 100000)} label="Tổng doanh thu (đ)" trend="+8%" trendDir="up" color="green" delay={200} />
            <AnimatedStatCard icon={CalendarCheck} value={todayCheckins} label="Check-in hôm nay" trend="+5" trendDir="up" color="orange" delay={300} />
            <AnimatedStatCard icon={TrendingUp} value={92} label="Tỷ lệ duy trì" trend="-2%" trendDir="down" color="red" delay={400} />
          </div>

          <div className="grid-3">
            <div className="panel" style={{ animationDelay: '0.3s' }}>
              <div className="panel-header">
                <h3>📊 Doanh thu theo tháng</h3>
              </div>
              <div className="panel-body">
                <ResponsiveContainer width="100%" height={260}>
                  <AreaChart data={revenueData}>
                    <defs>
                      <linearGradient id="colorRevenue" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor="#6c5ce7" stopOpacity={0.3} />
                        <stop offset="95%" stopColor="#6c5ce7" stopOpacity={0} />
                      </linearGradient>
                    </defs>
                    <XAxis dataKey="month" stroke="#55556a" fontSize={12} />
                    <YAxis stroke="#55556a" fontSize={12} tickFormatter={v => `${v/1000000}M`} />
                    <Tooltip content={<CustomTooltip />} />
                    <Area type="monotone" dataKey="revenue" stroke="#6c5ce7" strokeWidth={2.5} fill="url(#colorRevenue)" />
                  </AreaChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="panel" style={{ animationDelay: '0.45s' }}>
              <div className="panel-header">
                <h3>⚡ Hoạt động gần đây</h3>
              </div>
              <div className="panel-body">
                <div className="activity-list">
                  {activities.map((a, i) => (
                    <div key={i} className="activity-item">
                      <div className={`activity-icon ${a.type}`}>
                        {a.type === 'checkin' ? <LogIn size={16} /> : a.type === 'register' ? <UserPlus size={16} /> : <DollarSign size={16} />}
                      </div>
                      <div>
                        <div className="activity-text">{a.text}</div>
                        <div className="activity-time">{a.time}</div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>

          <div className="panel" style={{ animationDelay: '0.6s' }}>
            <div className="panel-header">
              <h3>👥 Tăng trưởng hội viên</h3>
            </div>
            <div className="panel-body">
              <ResponsiveContainer width="100%" height={220}>
                <BarChart data={memberData}>
                  <XAxis dataKey="month" stroke="#55556a" fontSize={12} />
                  <YAxis stroke="#55556a" fontSize={12} />
                  <Tooltip content={<CustomTooltip />} />
                  <Bar dataKey="members" fill="#00cec9" radius={[6, 6, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      </PageTransition>
    </>
  );
}
