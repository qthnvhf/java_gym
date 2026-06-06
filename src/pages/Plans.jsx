import { useState } from 'react';
import { Check, Dumbbell, UserCog } from 'lucide-react';
import { useStore } from '../store';
import TopBar from '../components/TopBar';
import { PageTransition } from '../components/AnimationWrappers';

function PlanCard({ plan, index, popular }) {
  const priceUnit = plan.unit === 'buổi' ? '/buổi' : plan.duration ? `/${plan.duration} tháng` : '';
  const savingsPercent = plan.duration === 3 ? '~11%' : plan.duration === 6 ? '~22%' : null;

  return (
    <div className="panel plan-card-animated" style={{ position: 'relative', overflow: 'hidden' }}>
      <div style={{ height: 4, background: `linear-gradient(90deg, ${plan.color}, ${plan.color}88)` }} />
      <div className="panel-body" style={{ textAlign: 'center', padding: '36px 28px' }}>
        {popular && <div className="plan-ribbon">PHỔ BIẾN</div>}

        <div style={{
          width: 56, height: 56, borderRadius: '50%',
          background: `${plan.color}20`, color: plan.color,
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          margin: '0 auto 16px', fontSize: '1.5rem', fontWeight: 800,
          animation: 'breatheGlow 3s ease-in-out infinite',
        }}>
          {plan.name.charAt(0)}
        </div>

        <h3 style={{ fontSize: '1.3rem', fontWeight: 700, marginBottom: 8 }}>{plan.name}</h3>

        <div style={{ fontSize: '2rem', fontWeight: 800, color: plan.color, marginBottom: 4 }}>
          {plan.price.toLocaleString('vi-VN')}
          <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', fontWeight: 500 }}>đ</span>
        </div>

        <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: 4 }}>
          {priceUnit}
        </div>

        {savingsPercent && plan.category === 'individual' && (
          <div style={{
            display: 'inline-block', padding: '3px 12px', borderRadius: 20,
            background: 'var(--green-glow)', color: 'var(--green)',
            fontSize: '0.72rem', fontWeight: 700, marginBottom: 16,
            animation: 'successPop 0.5s ease backwards',
            animationDelay: `${0.5 + index * 0.1}s`,
          }}>
            Tiết kiệm {savingsPercent}
          </div>
        )}

        {plan.duration > 0 && plan.category === 'individual' && (
          <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginBottom: 16 }}>
            ≈ {Math.round(plan.price / plan.duration).toLocaleString('vi-VN')}đ/tháng
          </div>
        )}

        <div style={{ textAlign: 'left', marginTop: 8 }}>
          {plan.features.map((f, j) => (
            <div key={j} style={{
              display: 'flex', alignItems: 'center', gap: 10,
              padding: '8px 0', fontSize: '0.88rem', color: 'var(--text-secondary)',
              animation: 'authFieldSlide 0.5s ease backwards',
              animationDelay: `${0.3 + j * 0.08}s`,
            }}>
              <Check size={16} style={{ color: plan.color, flexShrink: 0 }} />
              {f}
            </div>
          ))}
        </div>

        <button className="btn btn-primary" style={{
          width: '100%', marginTop: 24,
          background: `linear-gradient(135deg, ${plan.color}, ${plan.color}cc)`,
        }}>
          Chọn gói này
        </button>
      </div>
    </div>
  );
}

export default function Plans() {
  const { plans } = useStore();
  const [activeTab, setActiveTab] = useState('individual');

  const individualPlans = plans.filter(p => p.category === 'individual');
  const ptPlans = plans.filter(p => p.category === 'pt');
  const currentPlans = activeTab === 'individual' ? individualPlans : ptPlans;

  return (
    <>
      <TopBar title="Gói tập" subtitle="Chọn gói phù hợp với bạn" />
      <PageTransition>
        <div className="page-content">
          {/* Tab Switcher */}
          <div style={{
            display: 'flex', gap: 0, marginBottom: 32,
            background: 'var(--bg-card)', borderRadius: 'var(--radius-lg)',
            border: '1px solid var(--border)', padding: 4, maxWidth: 500, margin: '0 auto 32px',
          }}>
            <button
              onClick={() => setActiveTab('individual')}
              style={{
                flex: 1, padding: '14px 20px', borderRadius: 'var(--radius)',
                border: 'none', cursor: 'pointer', fontFamily: 'var(--font)',
                fontSize: '0.9rem', fontWeight: 700, display: 'flex', alignItems: 'center',
                justifyContent: 'center', gap: 10, transition: 'all 0.3s ease',
                background: activeTab === 'individual' ? 'linear-gradient(135deg, #6c5ce7, #a29bfe)' : 'transparent',
                color: activeTab === 'individual' ? '#fff' : 'var(--text-secondary)',
                boxShadow: activeTab === 'individual' ? '0 4px 16px rgba(108,92,231,0.3)' : 'none',
              }}
            >
              <Dumbbell size={18} />
              Tập cá nhân
            </button>
            <button
              onClick={() => setActiveTab('pt')}
              style={{
                flex: 1, padding: '14px 20px', borderRadius: 'var(--radius)',
                border: 'none', cursor: 'pointer', fontFamily: 'var(--font)',
                fontSize: '0.9rem', fontWeight: 700, display: 'flex', alignItems: 'center',
                justifyContent: 'center', gap: 10, transition: 'all 0.3s ease',
                background: activeTab === 'pt' ? 'linear-gradient(135deg, #e17055, #ff6b6b)' : 'transparent',
                color: activeTab === 'pt' ? '#fff' : 'var(--text-secondary)',
                boxShadow: activeTab === 'pt' ? '0 4px 16px rgba(225,112,85,0.3)' : 'none',
              }}
            >
              <UserCog size={18} />
              Tập có PT
            </button>
          </div>

          {/* Section Title */}
          <div style={{ textAlign: 'center', marginBottom: 28 }}>
            <h2 style={{
              fontSize: '1.6rem', fontWeight: 800, marginBottom: 8,
              animation: 'authFieldSlide 0.4s ease',
            }}>
              {activeTab === 'individual' ? '🏋️ Gói tập cá nhân' : '👨‍🏫 Gói tập có PT'}
            </h2>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.92rem', maxWidth: 500, margin: '0 auto' }}>
              {activeTab === 'individual'
                ? 'Tự do tập luyện với đầy đủ thiết bị hiện đại, không giới hạn thời gian trong ngày.'
                : 'Tập luyện cùng huấn luyện viên cá nhân, được lên giáo án riêng và theo dõi tiến độ.'
              }
            </p>
          </div>

          {/* Plan Cards */}
          <div key={activeTab} style={{
            display: 'grid',
            gridTemplateColumns: `repeat(auto-fit, minmax(280px, 1fr))`,
            gap: 24, maxWidth: currentPlans.length <= 2 ? 700 : 1000,
            margin: '0 auto',
          }}>
            {currentPlans.map((plan, i) => (
              <PlanCard key={plan.id} plan={plan} index={i} popular={plan.popular} />
            ))}
          </div>

          {/* Comparison hint */}
          <div style={{
            textAlign: 'center', marginTop: 40, padding: '20px 24px',
            background: 'var(--bg-card)', border: '1px solid var(--border)',
            borderRadius: 'var(--radius-lg)', maxWidth: 600, margin: '40px auto 0',
            animation: 'cardSlideUp 0.6s ease backwards', animationDelay: '0.5s',
          }}>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', lineHeight: 1.7 }}>
              {activeTab === 'individual' ? (
                <>💡 <strong style={{ color: 'var(--accent-light)' }}>Mẹo:</strong> Gói 3 tháng tiết kiệm hơn ~11% so với mua từng tháng, gói 6 tháng tiết kiệm ~22%!</>
              ) : (
                <>💪 <strong style={{ color: 'var(--accent-light)' }}>Lưu ý:</strong> Gói PT theo tháng đã bao gồm quyền sử dụng phòng tập. Bạn chỉ cần 1 gói duy nhất!</>
              )}
            </p>
          </div>
        </div>
      </PageTransition>
    </>
  );
}
