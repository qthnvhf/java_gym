import { useState } from 'react';
import { Plus, Wrench, X } from 'lucide-react';
import { useStore } from '../store';
import TopBar from '../components/TopBar';
import { PageTransition } from '../components/AnimationWrappers';
import AnimatedTable, { AnimatedRow } from '../components/AnimatedTable';

function EquipmentModal({ onClose, onSave }) {
  const [form, setForm] = useState({ name: '', brand: '', quantity: 1, status: 'good', lastMaintenance: new Date().toISOString().split('T')[0] });
  const set = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h3>Thêm thiết bị mới</h3>
          <button className="modal-close" onClick={onClose}><X size={16} /></button>
        </div>
        <div className="modal-body">
          <div className="form-group">
            <label className="form-label">Tên thiết bị</label>
            <input className="form-input" value={form.name} onChange={e => set('name', e.target.value)} placeholder="VD: Máy chạy bộ" />
          </div>
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Thương hiệu</label>
              <input className="form-input" value={form.brand} onChange={e => set('brand', e.target.value)} placeholder="VD: Life Fitness" />
            </div>
            <div className="form-group">
              <label className="form-label">Số lượng</label>
              <input className="form-input" type="number" min={1} value={form.quantity} onChange={e => set('quantity', +e.target.value)} />
            </div>
          </div>
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Tình trạng</label>
              <select className="form-select" value={form.status} onChange={e => set('status', e.target.value)}>
                <option value="good">Tốt</option>
                <option value="maintenance">Bảo trì</option>
                <option value="broken">Hỏng</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Bảo trì gần nhất</label>
              <input className="form-input" type="date" value={form.lastMaintenance} onChange={e => set('lastMaintenance', e.target.value)} />
            </div>
          </div>
        </div>
        <div className="modal-footer">
          <button className="btn btn-secondary" onClick={onClose}>Hủy</button>
          <button className="btn btn-primary" onClick={() => { if (form.name) onSave(form); }}>Thêm</button>
        </div>
      </div>
    </div>
  );
}

const statusMap = { good: { label: 'Tốt', cls: 'active' }, maintenance: { label: 'Bảo trì', cls: 'pending' }, broken: { label: 'Hỏng', cls: 'expired' } };

export default function Equipment() {
  const { equipment, addEquipment, updateEquipment } = useStore();
  const [showModal, setShowModal] = useState(false);

  return (
    <>
      <TopBar title="Thiết bị" subtitle={`${equipment.length} thiết bị`} />
      <PageTransition><div className="page-content">
        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 20 }}>
          <div className="btn-group">
            <span className="status-badge active" style={{ padding: '6px 14px' }}>Tốt: {equipment.filter(e => e.status === 'good').length}</span>
            <span className="status-badge pending" style={{ padding: '6px 14px' }}>Bảo trì: {equipment.filter(e => e.status === 'maintenance').length}</span>
            <span className="status-badge expired" style={{ padding: '6px 14px' }}>Hỏng: {equipment.filter(e => e.status === 'broken').length}</span>
          </div>
          <button className="btn btn-primary" onClick={() => setShowModal(true)}><Plus size={16} /> Thêm thiết bị</button>
        </div>

        <AnimatedTable>
          <div className="panel">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Thiết bị</th>
                  <th>Thương hiệu</th>
                  <th>Số lượng</th>
                  <th>Tình trạng</th>
                  <th>Bảo trì gần nhất</th>
                  <th style={{ textAlign: 'right' }}>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {equipment.map((e, idx) => {
                  const s = statusMap[e.status];
                  return (
                    <AnimatedRow key={e.id} index={idx}>
                      <td style={{ fontWeight: 600 }}>{e.name}</td>
                      <td style={{ color: 'var(--text-secondary)' }}>{e.brand}</td>
                      <td>{e.quantity}</td>
                      <td><span className={`status-badge ${s.cls}`}><span className="status-dot" />{s.label}</span></td>
                      <td style={{ color: 'var(--text-secondary)', fontSize: '0.83rem' }}>{e.lastMaintenance}</td>
                      <td>
                        <div className="btn-group" style={{ justifyContent: 'flex-end' }}>
                          {e.status === 'broken' && (
                            <button className="btn btn-secondary btn-sm" onClick={() => updateEquipment(e.id, { status: 'maintenance' })}>
                              <Wrench size={14} /> Bảo trì
                            </button>
                          )}
                          {e.status === 'maintenance' && (
                            <button className="btn btn-secondary btn-sm" style={{ borderColor: 'var(--green)', color: 'var(--green)' }} onClick={() => updateEquipment(e.id, { status: 'good', lastMaintenance: new Date().toISOString().split('T')[0] })}>
                              ✓ Hoàn tất
                            </button>
                          )}
                        </div>
                      </td>
                    </AnimatedRow>
                  );
                })}
              </tbody>
            </table>
          </div>
        </AnimatedTable>

        {showModal && <EquipmentModal onClose={() => setShowModal(false)} onSave={d => { addEquipment(d); setShowModal(false); }} />}
      </div></PageTransition>
    </>
  );
}
