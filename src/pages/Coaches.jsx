import { useState } from 'react';
import { Plus, X, Clock, Users, Star, Phone, Mail, Calendar, ChevronLeft, ChevronRight, Award, MapPin } from 'lucide-react';
import { useStore } from '../store';
import TopBar from '../components/TopBar';
import { PageTransition } from '../components/AnimationWrappers';

const DAYS = ['Thứ 2', 'Thứ 3', 'Thứ 4', 'Thứ 5', 'Thứ 6', 'Thứ 7', 'CN'];
const TIME_SLOTS = ['06:00', '07:00', '08:00', '09:00', '10:00', '14:00', '15:00', '16:00', '17:00', '18:00', '19:00', '20:00'];

const specialtyColors = {
  'Gym & Tạ': '#6c5ce7',
  'Yoga': '#00cec9',
  'Cardio': '#e17055',
  'Boxing': '#ff6b6b',
  'CrossFit': '#ffa502',
  'Pilates': '#a29bfe',
  'Dinh dưỡng': '#00b894',
  'Calisthenics': '#0984e3',
};

function CoachModal({ coach, onClose, onSave }) {
  const [form, setForm] = useState(coach || {
    name: '', phone: '', email: '', specialty: 'Gym & Tạ',
    experience: '', certifications: '', bio: '', status: 'active',
  });
  const set = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()} style={{ maxWidth: 560 }}>
        <div className="modal-header">
          <h3>{coach ? 'Chỉnh sửa HLV' : 'Thêm huấn luyện viên'}</h3>
          <button className="modal-close" onClick={onClose}><X size={16} /></button>
        </div>
        <div className="modal-body">
          <div className="form-group">
            <label className="form-label">Họ tên *</label>
            <input className="form-input" value={form.name} onChange={e => set('name', e.target.value)} placeholder="Tên huấn luyện viên" />
          </div>
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Số điện thoại</label>
              <input className="form-input" value={form.phone} onChange={e => set('phone', e.target.value)} placeholder="0901234567" />
            </div>
            <div className="form-group">
              <label className="form-label">Email</label>
              <input className="form-input" value={form.email} onChange={e => set('email', e.target.value)} placeholder="email@example.com" />
            </div>
          </div>
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Chuyên môn</label>
              <select className="form-select" value={form.specialty} onChange={e => set('specialty', e.target.value)}>
                {Object.keys(specialtyColors).map(s => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Kinh nghiệm</label>
              <input className="form-input" value={form.experience} onChange={e => set('experience', e.target.value)} placeholder="VD: 5 năm" />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Chứng chỉ</label>
            <input className="form-input" value={form.certifications} onChange={e => set('certifications', e.target.value)} placeholder="VD: ACE, NASM, ISSA..." />
          </div>
          <div className="form-group">
            <label className="form-label">Giới thiệu</label>
            <textarea className="form-input" rows={3} value={form.bio} onChange={e => set('bio', e.target.value)} placeholder="Giới thiệu ngắn về HLV..." style={{ resize: 'none' }} />
          </div>
        </div>
        <div className="modal-footer">
          <button className="btn btn-secondary" onClick={onClose}>Hủy</button>
          <button className="btn btn-primary" onClick={() => { if (form.name) onSave(form); }}>
            {coach ? 'Cập nhật' : 'Thêm HLV'}
          </button>
        </div>
      </div>
    </div>
  );
}

function ScheduleModal({ coach, schedules, onClose, onSave }) {
  const existing = schedules.filter(s => s.coachId === coach.id);
  const [selected, setSelected] = useState(() => {
    const map = {};
    existing.forEach(s => { map[`${s.day}-${s.time}`] = s.session; });
    return map;
  });
  const [sessionType, setSessionType] = useState('PT cá nhân');

  const toggle = (day, time) => {
    const key = `${day}-${time}`;
    setSelected(prev => {
      const next = { ...prev };
      if (next[key]) delete next[key];
      else next[key] = sessionType;
      return next;
    });
  };

  const handleSave = () => {
    const newSchedules = Object.entries(selected).map(([key, session]) => {
      const [day, time] = key.split('-');
      return { coachId: coach.id, coachName: coach.name, day, time, session };
    });
    onSave(coach.id, newSchedules);
    onClose();
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()} style={{ maxWidth: 900, maxHeight: '90vh' }}>
        <div className="modal-header">
          <div>
            <h3>📅 Lịch trình — {coach.name}</h3>
            <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: 2 }}>{coach.specialty}</p>
          </div>
          <button className="modal-close" onClick={onClose}><X size={16} /></button>
        </div>
        <div className="modal-body" style={{ overflowX: 'auto' }}>
          <div style={{ display: 'flex', gap: 10, marginBottom: 16, flexWrap: 'wrap' }}>
            <span style={{ fontSize: '0.82rem', color: 'var(--text-secondary)', alignSelf: 'center' }}>Loại buổi tập:</span>
            {['PT cá nhân', 'Lớp nhóm', 'Yoga', 'Boxing', 'CrossFit'].map(type => (
              <button key={type} className={`btn btn-sm ${sessionType === type ? 'btn-primary' : 'btn-secondary'}`}
                onClick={() => setSessionType(type)} style={{ fontSize: '0.75rem' }}>
                {type}
              </button>
            ))}
          </div>
          <div className="coach-schedule-grid">
            <div className="schedule-header">
              <div className="schedule-time-label">Giờ</div>
              {DAYS.map(d => <div key={d} className="schedule-day-label">{d}</div>)}
            </div>
            {TIME_SLOTS.map(time => (
              <div key={time} className="schedule-row">
                <div className="schedule-time-cell">{time}</div>
                {DAYS.map(day => {
                  const key = `${day}-${time}`;
                  const session = selected[key];
                  return (
                    <div key={key}
                      className={`schedule-cell ${session ? 'schedule-cell-active' : ''}`}
                      onClick={() => toggle(day, time)}
                      title={session || 'Click để thêm'}>
                      {session && <span className="schedule-cell-text">{session}</span>}
                    </div>
                  );
                })}
              </div>
            ))}
          </div>
          <div style={{ display: 'flex', gap: 16, marginTop: 12, fontSize: '0.75rem', color: 'var(--text-muted)' }}>
            <span>💡 Click vào ô để thêm/xóa buổi tập</span>
            <span>📊 Tổng: <strong style={{ color: 'var(--accent-light)' }}>{Object.keys(selected).length}</strong> buổi/tuần</span>
          </div>
        </div>
        <div className="modal-footer">
          <button className="btn btn-secondary" onClick={onClose}>Hủy</button>
          <button className="btn btn-primary" onClick={handleSave}>
            <Calendar size={16} /> Lưu lịch trình
          </button>
        </div>
      </div>
    </div>
  );
}

function CoachCard({ coach, schedules, onEdit, onSchedule, onToggleStatus }) {
  const coachSchedules = schedules.filter(s => s.coachId === coach.id);
  const totalSessions = coachSchedules.length;
  const color = specialtyColors[coach.specialty] || '#6c5ce7';

  return (
    <div className="coach-card tilt-card">
      <div className="coach-card-accent" style={{ background: `linear-gradient(90deg, ${color}, ${color}88)` }} />
      <div className="coach-card-body">
        <div className="coach-card-top">
          <div className="coach-avatar" style={{ background: coach.avatar || color }}>
            {coach.name.charAt(0)}
          </div>
          <div className="coach-info">
            <h4 className="coach-name">{coach.name}</h4>
            <span className="coach-specialty" style={{ color, background: `${color}18` }}>{coach.specialty}</span>
          </div>
          <span className={`status-badge ${coach.status === 'active' ? 'active' : 'expired'}`}>
            <span className="status-dot" />
            {coach.status === 'active' ? 'Đang làm' : 'Nghỉ'}
          </span>
        </div>

        {coach.bio && (
          <p className="coach-bio">{coach.bio}</p>
        )}

        <div className="coach-stats">
          <div className="coach-stat">
            <Award size={14} />
            <span>{coach.experience || 'N/A'}</span>
          </div>
          <div className="coach-stat">
            <Calendar size={14} />
            <span>{totalSessions} buổi/tuần</span>
          </div>
          {coach.phone && (
            <div className="coach-stat">
              <Phone size={14} />
              <span>{coach.phone}</span>
            </div>
          )}
        </div>

        {coach.certifications && (
          <div className="coach-certs">
            {coach.certifications.split(',').map((c, i) => (
              <span key={i} className="coach-cert-badge">{c.trim()}</span>
            ))}
          </div>
        )}

        {/* Mini weekly schedule preview */}
        {totalSessions > 0 && (
          <div className="coach-mini-schedule">
            {DAYS.map(day => {
              const daySessions = coachSchedules.filter(s => s.day === day);
              return (
                <div key={day} className="mini-day" title={daySessions.map(s => `${s.time} - ${s.session}`).join('\n')}>
                  <span className="mini-day-label">{day.replace('Thứ ', 'T')}</span>
                  <div className="mini-day-dots">
                    {daySessions.length > 0 ? daySessions.slice(0, 3).map((s, i) => (
                      <span key={i} className="mini-dot" style={{ background: color }} />
                    )) : <span className="mini-dot empty" />}
                  </div>
                </div>
              );
            })}
          </div>
        )}

        <div className="coach-card-actions">
          <button className="btn btn-secondary btn-sm" onClick={() => onSchedule(coach)}>
            <Clock size={14} /> Lịch trình
          </button>
          <button className="btn btn-secondary btn-sm" onClick={() => onEdit(coach)}>
            ✏️ Sửa
          </button>
          <button className={`btn btn-sm ${coach.status === 'active' ? 'btn-danger' : 'btn-primary'}`}
            onClick={() => onToggleStatus(coach.id)} style={{ fontSize: '0.75rem' }}>
            {coach.status === 'active' ? 'Cho nghỉ' : 'Kích hoạt'}
          </button>
        </div>
      </div>
    </div>
  );
}

export default function Coaches() {
  const { coaches, coachSchedules, addCoach, updateCoach, setCoachSchedules } = useStore();
  const [modal, setModal] = useState(null); // null | 'add' | coach object
  const [scheduleModal, setScheduleModal] = useState(null); // null | coach object
  const [filter, setFilter] = useState('all');
  const [view, setView] = useState('cards'); // 'cards' | 'schedule'

  const filtered = coaches.filter(c => {
    if (filter === 'all') return true;
    if (filter === 'active') return c.status === 'active';
    return c.specialty === filter;
  });

  const handleSaveCoach = (form) => {
    if (modal === 'add') addCoach(form);
    else updateCoach(modal.id, form);
    setModal(null);
  };

  const handleSaveSchedule = (coachId, newSchedules) => {
    setCoachSchedules(coachId, newSchedules);
  };

  const handleToggleStatus = (id) => {
    const coach = coaches.find(c => c.id === id);
    if (coach) updateCoach(id, { status: coach.status === 'active' ? 'inactive' : 'active' });
  };

  const activeCoaches = coaches.filter(c => c.status === 'active').length;
  const specialties = [...new Set(coaches.map(c => c.specialty))];
  const totalWeeklySessions = coachSchedules.length;

  return (
    <>
      <TopBar title="Huấn luyện viên" subtitle={`${coaches.length} HLV — ${totalWeeklySessions} buổi/tuần`} />
      <PageTransition>
        <div className="page-content">
          {/* Stats */}
          <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', marginBottom: 24 }}>
            <div className="stat-card purple">
              <div className="stat-card-header">
                <div className="stat-card-icon"><Users size={20} /></div>
              </div>
              <div className="stat-card-value">{coaches.length}</div>
              <div className="stat-card-label">Tổng HLV</div>
            </div>
            <div className="stat-card green">
              <div className="stat-card-header">
                <div className="stat-card-icon"><Star size={20} /></div>
              </div>
              <div className="stat-card-value">{activeCoaches}</div>
              <div className="stat-card-label">Đang hoạt động</div>
            </div>
            <div className="stat-card orange">
              <div className="stat-card-header">
                <div className="stat-card-icon"><Calendar size={20} /></div>
              </div>
              <div className="stat-card-value">{totalWeeklySessions}</div>
              <div className="stat-card-label">Buổi tập/tuần</div>
            </div>
            <div className="stat-card red">
              <div className="stat-card-header">
                <div className="stat-card-icon"><Award size={20} /></div>
              </div>
              <div className="stat-card-value">{specialties.length}</div>
              <div className="stat-card-label">Chuyên môn</div>
            </div>
          </div>

          {/* Toolbar */}
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20, flexWrap: 'wrap', gap: 12 }}>
            <div className="btn-group" style={{ flexWrap: 'wrap' }}>
              <button className={`btn btn-sm ${filter === 'all' ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setFilter('all')}>
                Tất cả ({coaches.length})
              </button>
              <button className={`btn btn-sm ${filter === 'active' ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setFilter('active')}>
                Đang làm ({activeCoaches})
              </button>
              {specialties.map(s => (
                <button key={s} className={`btn btn-sm ${filter === s ? 'btn-primary' : 'btn-secondary'}`}
                  onClick={() => setFilter(s)} style={filter === s ? {} : { borderColor: specialtyColors[s], color: specialtyColors[s] }}>
                  {s}
                </button>
              ))}
            </div>
            <div className="btn-group">
              <button className={`btn btn-sm ${view === 'cards' ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setView('cards')}>
                🗂️ Thẻ
              </button>
              <button className={`btn btn-sm ${view === 'schedule' ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setView('schedule')}>
                📅 Lịch tổng
              </button>
              <button className="btn btn-primary" onClick={() => setModal('add')}>
                <Plus size={16} /> Thêm HLV
              </button>
            </div>
          </div>

          {/* Cards View */}
          {view === 'cards' && (
            <div className="coaches-grid">
              {filtered.map(coach => (
                <CoachCard
                  key={coach.id}
                  coach={coach}
                  schedules={coachSchedules}
                  onEdit={(c) => setModal(c)}
                  onSchedule={(c) => setScheduleModal(c)}
                  onToggleStatus={handleToggleStatus}
                />
              ))}
              {filtered.length === 0 && (
                <div className="empty-state" style={{ gridColumn: '1 / -1' }}>
                  <p>Không tìm thấy HLV nào.</p>
                </div>
              )}
            </div>
          )}

          {/* Full Schedule View */}
          {view === 'schedule' && (
            <div className="panel" style={{ animationDelay: '0.2s' }}>
              <div className="panel-header">
                <h3>📅 Lịch trình tổng hợp tất cả HLV</h3>
              </div>
              <div className="panel-body" style={{ overflowX: 'auto' }}>
                <div className="coach-schedule-grid full-schedule">
                  <div className="schedule-header">
                    <div className="schedule-time-label">Giờ</div>
                    {DAYS.map(d => <div key={d} className="schedule-day-label">{d}</div>)}
                  </div>
                  {TIME_SLOTS.map(time => (
                    <div key={time} className="schedule-row">
                      <div className="schedule-time-cell">{time}</div>
                      {DAYS.map(day => {
                        const sessions = coachSchedules.filter(s => s.day === day && s.time === time);
                        return (
                          <div key={`${day}-${time}`} className={`schedule-cell ${sessions.length ? 'schedule-cell-filled' : ''}`}>
                            {sessions.map((s, i) => {
                              const coach = coaches.find(c => c.id === s.coachId);
                              const color = coach ? specialtyColors[coach.specialty] || '#6c5ce7' : '#6c5ce7';
                              return (
                                <div key={i} className="schedule-session-tag" style={{ background: `${color}20`, color, borderLeft: `3px solid ${color}` }}>
                                  <strong>{s.coachName?.split(' ').pop()}</strong>
                                  <span>{s.session}</span>
                                </div>
                              );
                            })}
                          </div>
                        );
                      })}
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {/* Modals */}
          {modal && <CoachModal coach={modal === 'add' ? null : modal} onClose={() => setModal(null)} onSave={handleSaveCoach} />}
          {scheduleModal && <ScheduleModal coach={scheduleModal} schedules={coachSchedules} onClose={() => setScheduleModal(null)} onSave={handleSaveSchedule} />}
        </div>
      </PageTransition>
    </>
  );
}
