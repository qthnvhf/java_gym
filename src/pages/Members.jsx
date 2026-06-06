import { useState } from 'react';
import { UserPlus, Pencil, Trash2, X } from 'lucide-react';
import { useStore } from '../store';
import TopBar from '../components/TopBar';
import { PageTransition } from '../components/AnimationWrappers';
import AnimatedTable, { AnimatedRow } from '../components/AnimatedTable';

function MemberModal({ member, onClose, onSave }) {
  const { plans } = useStore();
  const [form, setForm] = useState(member || { name: '', email: '', phone: '', plan: 'Basic', joinDate: new Date().toISOString().split('T')[0], expiry: '' });
  const set = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h3>{member ? 'Chỉnh sửa hội viên' : 'Thêm hội viên mới'}</h3>
          <button className="modal-close" onClick={onClose}><X size={16} /></button>
        </div>
        <div className="modal-body">
          <div className="form-group">
            <label className="form-label">Họ tên</label>
            <input className="form-input" value={form.name} onChange={e => set('name', e.target.value)} placeholder="Nhập họ tên" />
          </div>
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Email</label>
              <input className="form-input" value={form.email} onChange={e => set('email', e.target.value)} placeholder="email@example.com" />
            </div>
            <div className="form-group">
              <label className="form-label">Số điện thoại</label>
              <input className="form-input" value={form.phone} onChange={e => set('phone', e.target.value)} placeholder="0901234567" />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Gói tập</label>
            <select className="form-select" value={form.plan} onChange={e => set('plan', e.target.value)}>
              {plans.map(p => <option key={p.id} value={p.name}>{p.name} - {p.price.toLocaleString('vi-VN')}đ/{p.duration} tháng</option>)}
            </select>
          </div>
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Ngày tham gia</label>
              <input className="form-input" type="date" value={form.joinDate} onChange={e => set('joinDate', e.target.value)} />
            </div>
            <div className="form-group">
              <label className="form-label">Ngày hết hạn</label>
              <input className="form-input" type="date" value={form.expiry} onChange={e => set('expiry', e.target.value)} />
            </div>
          </div>
        </div>
        <div className="modal-footer">
          <button className="btn btn-secondary" onClick={onClose}>Hủy</button>
          <button className="btn btn-primary" onClick={() => { if (form.name) onSave(form); }}>
            {member ? 'Cập nhật' : 'Thêm mới'}
          </button>
        </div>
      </div>
    </div>
  );
}

export default function Members() {
  const { members, addMember, updateMember, deleteMember } = useStore();
  const [modal, setModal] = useState(null); // null | 'add' | member object
  const [search, setSearch] = useState('');

  const filtered = members.filter(m => m.name.toLowerCase().includes(search.toLowerCase()) || m.phone.includes(search));

  const handleSave = (form) => {
    if (modal === 'add') addMember(form);
    else updateMember(modal.id, form);
    setModal(null);
  };

  return (
    <>
      <TopBar title="Hội viên" subtitle={`Tổng cộng ${members.length} hội viên`} />
      <PageTransition><div className="page-content">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
          <input className="form-input" style={{ maxWidth: 320 }} placeholder="🔍 Tìm theo tên hoặc SĐT..." value={search} onChange={e => setSearch(e.target.value)} />
          <button className="btn btn-primary" onClick={() => setModal('add')}><UserPlus size={16} /> Thêm hội viên</button>
        </div>

        <AnimatedTable>
          <div className="panel">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Hội viên</th>
                  <th>Số điện thoại</th>
                  <th>Gói tập</th>
                  <th>Trạng thái</th>
                  <th>Hết hạn</th>
                  <th style={{ textAlign: 'right' }}>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((m, i) => (
                  <AnimatedRow key={m.id} index={i}>
                    <td>
                      <div className="member-cell">
                        <div className="member-avatar" style={{ background: m.avatar, color: '#fff' }}>{m.name.charAt(0)}</div>
                        <div>
                          <div className="member-name">{m.name}</div>
                          <div className="member-email">{m.email}</div>
                        </div>
                      </div>
                    </td>
                    <td>{m.phone}</td>
                    <td><span style={{ fontWeight: 600 }}>{m.plan}</span></td>
                    <td>
                      <span className={`status-badge ${m.status}`}>
                        <span className="status-dot" />
                        {m.status === 'active' ? 'Hoạt động' : m.status === 'expired' ? 'Hết hạn' : 'Chờ duyệt'}
                      </span>
                    </td>
                    <td style={{ color: 'var(--text-secondary)', fontSize: '0.83rem' }}>{m.expiry}</td>
                    <td>
                      <div className="btn-group" style={{ justifyContent: 'flex-end' }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => setModal(m)}><Pencil size={14} /></button>
                        <button className="btn btn-danger btn-sm" onClick={() => deleteMember(m.id)}><Trash2 size={14} /></button>
                      </div>
                    </td>
                  </AnimatedRow>
                ))}
              </tbody>
            </table>
            {filtered.length === 0 && <div className="empty-state"><p>Không tìm thấy hội viên nào.</p></div>}
          </div>
        </AnimatedTable>

        {modal && <MemberModal member={modal === 'add' ? null : modal} onClose={() => setModal(null)} onSave={handleSave} />}
      </div></PageTransition>
    </>
  );
}
