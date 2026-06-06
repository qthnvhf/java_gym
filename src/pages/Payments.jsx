import { DollarSign } from 'lucide-react';
import { useStore } from '../store';
import TopBar from '../components/TopBar';
import { PageTransition } from '../components/AnimationWrappers';
import AnimatedTable, { AnimatedRow } from '../components/AnimatedTable';

export default function Payments() {
  const { payments } = useStore();
  const total = payments.reduce((s, p) => s + p.amount, 0);

  return (
    <>
      <TopBar title="Thanh toán" subtitle="Lịch sử giao dịch" />
      <PageTransition><div className="page-content">
        <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))' }}>
          <div className="stat-card green">
            <div className="stat-card-header">
              <div className="stat-card-icon"><DollarSign size={20} /></div>
            </div>
            <div className="stat-card-value">{(total / 1000000).toFixed(1)}M đ</div>
            <div className="stat-card-label">Tổng doanh thu</div>
          </div>
          <div className="stat-card purple">
            <div className="stat-card-header">
              <div className="stat-card-icon"><DollarSign size={20} /></div>
            </div>
            <div className="stat-card-value">{payments.length}</div>
            <div className="stat-card-label">Số giao dịch</div>
          </div>
          <div className="stat-card orange">
            <div className="stat-card-header">
              <div className="stat-card-icon"><DollarSign size={20} /></div>
            </div>
            <div className="stat-card-value">{Math.round(total / payments.length / 1000)}K đ</div>
            <div className="stat-card-label">Trung bình / giao dịch</div>
          </div>
        </div>

        <AnimatedTable>
          <div className="panel">
            <div className="panel-header"><h3>💳 Lịch sử thanh toán</h3></div>
            <table className="data-table">
              <thead>
                <tr>
                  <th>Hội viên</th>
                  <th>Gói tập</th>
                  <th>Số tiền</th>
                  <th>Phương thức</th>
                  <th>Ngày</th>
                </tr>
              </thead>
              <tbody>
                {payments.map((p, i) => (
                  <AnimatedRow key={p.id} index={i}>
                    <td style={{ fontWeight: 600 }}>{p.memberName}</td>
                    <td>{p.plan}</td>
                    <td style={{ color: 'var(--green)', fontWeight: 700 }}>{p.amount.toLocaleString('vi-VN')}đ</td>
                    <td>
                      <span className="status-badge active">{p.method}</span>
                    </td>
                    <td style={{ color: 'var(--text-secondary)' }}>{p.date}</td>
                  </AnimatedRow>
                ))}
              </tbody>
            </table>
          </div>
        </AnimatedTable>
      </div></PageTransition>
    </>
  );
}
