import { createContext, useContext, useState } from 'react';

const StoreContext = createContext();
export const useStore = () => useContext(StoreContext);

const initialMembers = [
  { id: 1, name: 'Nguyễn Văn An', email: 'an@email.com', phone: '0901234567', plan: 'Premium', status: 'active', joinDate: '2026-01-15', expiry: '2026-07-15', avatar: '#6c5ce7' },
  { id: 2, name: 'Trần Thị Bình', email: 'binh@email.com', phone: '0912345678', plan: 'Basic', status: 'active', joinDate: '2026-02-20', expiry: '2026-05-20', avatar: '#00cec9' },
  { id: 3, name: 'Lê Hoàng Cường', email: 'cuong@email.com', phone: '0923456789', plan: 'VIP', status: 'active', joinDate: '2026-03-10', expiry: '2026-09-10', avatar: '#ffa502' },
  { id: 4, name: 'Phạm Minh Đức', email: 'duc@email.com', phone: '0934567890', plan: 'Basic', status: 'expired', joinDate: '2025-10-05', expiry: '2026-01-05', avatar: '#ff6b6b' },
  { id: 5, name: 'Hoàng Thị Em', email: 'em@email.com', phone: '0945678901', plan: 'Premium', status: 'active', joinDate: '2026-04-01', expiry: '2026-10-01', avatar: '#a29bfe' },
  { id: 6, name: 'Võ Quốc Phong', email: 'phong@email.com', phone: '0956789012', plan: 'VIP', status: 'active', joinDate: '2026-03-25', expiry: '2026-09-25', avatar: '#0984e3' },
  { id: 7, name: 'Đặng Thanh Giang', email: 'giang@email.com', phone: '0967890123', plan: 'Basic', status: 'pending', joinDate: '2026-05-10', expiry: '2026-08-10', avatar: '#e17055' },
  { id: 8, name: 'Bùi Văn Hải', email: 'hai@email.com', phone: '0978901234', plan: 'Premium', status: 'active', joinDate: '2026-04-18', expiry: '2026-10-18', avatar: '#00b894' },
];

const initialPlans = [
  { id: 1, name: '1 Tháng', price: 300000, duration: 1, category: 'individual', features: ['Phòng tập chính', 'Tủ khóa cá nhân', 'Nước uống miễn phí'], color: '#00cec9' },
  { id: 2, name: '3 Tháng', price: 800000, duration: 3, category: 'individual', features: ['Phòng tập chính', 'Tủ khóa cá nhân', 'Nước uống miễn phí', 'Yoga & Cardio'], color: '#6c5ce7', popular: true },
  { id: 3, name: '6 Tháng', price: 1400000, duration: 6, category: 'individual', features: ['Phòng tập chính', 'Tủ khóa cá nhân', 'Nước uống miễn phí', 'Yoga & Cardio', 'Xông hơi'], color: '#ffa502' },
  { id: 4, name: '1 Buổi', price: 100000, duration: 0, category: 'pt', unit: 'buổi', features: ['1 buổi tập cùng PT', 'Tư vấn dinh dưỡng', 'Lên giáo án cá nhân'], color: '#ff6b6b' },
  { id: 5, name: '1 Tháng', price: 1500000, duration: 1, category: 'pt', features: ['PT cá nhân không giới hạn', 'Tư vấn dinh dưỡng', 'Lên giáo án cá nhân', 'Theo dõi tiến độ', 'Hỗ trợ 24/7'], color: '#e17055', popular: true },
];

const initialPayments = [
  { id: 1, memberId: 1, memberName: 'Nguyễn Văn An', plan: 'Premium', amount: 900000, date: '2026-01-15', method: 'Chuyển khoản' },
  { id: 2, memberId: 2, memberName: 'Trần Thị Bình', plan: 'Basic', amount: 500000, date: '2026-02-20', method: 'Tiền mặt' },
  { id: 3, memberId: 3, memberName: 'Lê Hoàng Cường', plan: 'VIP', amount: 1500000, date: '2026-03-10', method: 'Chuyển khoản' },
  { id: 4, memberId: 5, memberName: 'Hoàng Thị Em', plan: 'Premium', amount: 900000, date: '2026-04-01', method: 'Thẻ tín dụng' },
  { id: 5, memberId: 6, memberName: 'Võ Quốc Phong', plan: 'VIP', amount: 1500000, date: '2026-03-25', method: 'Chuyển khoản' },
  { id: 6, memberId: 8, memberName: 'Bùi Văn Hải', plan: 'Premium', amount: 900000, date: '2026-04-18', method: 'Tiền mặt' },
];

const initialCheckins = [
  { id: 1, memberId: 1, memberName: 'Nguyễn Văn An', time: '2026-05-11T07:30:00', avatar: '#6c5ce7' },
  { id: 2, memberId: 3, memberName: 'Lê Hoàng Cường', time: '2026-05-11T08:15:00', avatar: '#ffa502' },
  { id: 3, memberId: 5, memberName: 'Hoàng Thị Em', time: '2026-05-11T09:00:00', avatar: '#a29bfe' },
  { id: 4, memberId: 6, memberName: 'Võ Quốc Phong', time: '2026-05-11T09:45:00', avatar: '#0984e3' },
];

const initialEquipment = [
  { id: 1, name: 'Máy chạy bộ', brand: 'Life Fitness', quantity: 8, status: 'good', lastMaintenance: '2026-04-01' },
  { id: 2, name: 'Tạ đơn (bộ)', brand: 'Rogue', quantity: 15, status: 'good', lastMaintenance: '2026-03-15' },
  { id: 3, name: 'Máy kéo cáp', brand: 'Technogym', quantity: 4, status: 'maintenance', lastMaintenance: '2026-05-05' },
  { id: 4, name: 'Ghế đẩy ngực', brand: 'Hammer Strength', quantity: 3, status: 'good', lastMaintenance: '2026-04-20' },
  { id: 5, name: 'Xe đạp tập', brand: 'Schwinn', quantity: 6, status: 'good', lastMaintenance: '2026-03-28' },
  { id: 6, name: 'Máy Elliptical', brand: 'Precor', quantity: 4, status: 'broken', lastMaintenance: '2026-02-10' },
];

const initialCoaches = [
  { id: 1, name: 'Trần Minh Tuấn', phone: '0911222333', email: 'tuan.pt@gympro.vn', specialty: 'Gym & Tạ', experience: '7 năm', certifications: 'ACE-CPT, NASM', bio: 'Chuyên gia tăng cơ giảm mỡ, từng thi đấu thể hình quốc gia.', status: 'active', avatar: '#6c5ce7' },
  { id: 2, name: 'Nguyễn Thị Lan', phone: '0922333444', email: 'lan.yoga@gympro.vn', specialty: 'Yoga', experience: '5 năm', certifications: 'RYT-500, Yoga Alliance', bio: 'Giảng viên Yoga trị liệu, chuyên Hatha và Vinyasa Flow.', status: 'active', avatar: '#00cec9' },
  { id: 3, name: 'Lê Văn Hùng', phone: '0933444555', email: 'hung.box@gympro.vn', specialty: 'Boxing', experience: '8 năm', certifications: 'ISSA, Boxing Coach Level 3', bio: 'Cựu võ sĩ boxing chuyên nghiệp, HLV đội tuyển trẻ.', status: 'active', avatar: '#ff6b6b' },
  { id: 4, name: 'Phạm Anh Đức', phone: '0944555666', email: 'duc.cf@gympro.vn', specialty: 'CrossFit', experience: '4 năm', certifications: 'CrossFit L2, CSCS', bio: 'HLV CrossFit đam mê, chuyên luyện sức bền và thể lực.', status: 'active', avatar: '#ffa502' },
  { id: 5, name: 'Vũ Thị Mai', phone: '0955666777', email: 'mai.pilates@gympro.vn', specialty: 'Pilates', experience: '6 năm', certifications: 'PMA-CPT, Stott Pilates', bio: 'Chuyên Pilates phục hồi chấn thương và tăng flexibility.', status: 'active', avatar: '#a29bfe' },
  { id: 6, name: 'Hoàng Đình Nam', phone: '0966777888', email: 'nam.cardio@gympro.vn', specialty: 'Cardio', experience: '3 năm', certifications: 'ACE-GFI', bio: 'HLV Cardio năng động, chuyên các lớp HIIT và Zumba.', status: 'inactive', avatar: '#e17055' },
];

const initialCoachSchedules = [
  { coachId: 1, coachName: 'Trần Minh Tuấn', day: 'Thứ 2', time: '07:00', session: 'PT cá nhân' },
  { coachId: 1, coachName: 'Trần Minh Tuấn', day: 'Thứ 2', time: '09:00', session: 'PT cá nhân' },
  { coachId: 1, coachName: 'Trần Minh Tuấn', day: 'Thứ 2', time: '17:00', session: 'Lớp nhóm' },
  { coachId: 1, coachName: 'Trần Minh Tuấn', day: 'Thứ 4', time: '07:00', session: 'PT cá nhân' },
  { coachId: 1, coachName: 'Trần Minh Tuấn', day: 'Thứ 4', time: '18:00', session: 'PT cá nhân' },
  { coachId: 1, coachName: 'Trần Minh Tuấn', day: 'Thứ 6', time: '08:00', session: 'Lớp nhóm' },
  { coachId: 1, coachName: 'Trần Minh Tuấn', day: 'Thứ 6', time: '17:00', session: 'PT cá nhân' },
  { coachId: 2, coachName: 'Nguyễn Thị Lan', day: 'Thứ 2', time: '06:00', session: 'Yoga' },
  { coachId: 2, coachName: 'Nguyễn Thị Lan', day: 'Thứ 3', time: '06:00', session: 'Yoga' },
  { coachId: 2, coachName: 'Nguyễn Thị Lan', day: 'Thứ 3', time: '18:00', session: 'Yoga' },
  { coachId: 2, coachName: 'Nguyễn Thị Lan', day: 'Thứ 5', time: '06:00', session: 'Yoga' },
  { coachId: 2, coachName: 'Nguyễn Thị Lan', day: 'Thứ 5', time: '18:00', session: 'Yoga' },
  { coachId: 2, coachName: 'Nguyễn Thị Lan', day: 'Thứ 7', time: '08:00', session: 'Yoga' },
  { coachId: 3, coachName: 'Lê Văn Hùng', day: 'Thứ 3', time: '17:00', session: 'Boxing' },
  { coachId: 3, coachName: 'Lê Văn Hùng', day: 'Thứ 3', time: '19:00', session: 'Boxing' },
  { coachId: 3, coachName: 'Lê Văn Hùng', day: 'Thứ 5', time: '17:00', session: 'Boxing' },
  { coachId: 3, coachName: 'Lê Văn Hùng', day: 'Thứ 5', time: '19:00', session: 'Boxing' },
  { coachId: 3, coachName: 'Lê Văn Hùng', day: 'Thứ 7', time: '09:00', session: 'Boxing' },
  { coachId: 4, coachName: 'Phạm Anh Đức', day: 'Thứ 2', time: '06:00', session: 'CrossFit' },
  { coachId: 4, coachName: 'Phạm Anh Đức', day: 'Thứ 4', time: '06:00', session: 'CrossFit' },
  { coachId: 4, coachName: 'Phạm Anh Đức', day: 'Thứ 4', time: '17:00', session: 'CrossFit' },
  { coachId: 4, coachName: 'Phạm Anh Đức', day: 'Thứ 6', time: '06:00', session: 'CrossFit' },
  { coachId: 4, coachName: 'Phạm Anh Đức', day: 'Thứ 7', time: '10:00', session: 'CrossFit' },
  { coachId: 5, coachName: 'Vũ Thị Mai', day: 'Thứ 2', time: '10:00', session: 'Pilates' },
  { coachId: 5, coachName: 'Vũ Thị Mai', day: 'Thứ 3', time: '10:00', session: 'Pilates' },
  { coachId: 5, coachName: 'Vũ Thị Mai', day: 'Thứ 4', time: '15:00', session: 'Pilates' },
  { coachId: 5, coachName: 'Vũ Thị Mai', day: 'Thứ 6', time: '10:00', session: 'Pilates' },
];

function loadPendingMembers() {
  try {
    const data = localStorage.getItem('gympro_pending_members');
    return data ? JSON.parse(data) : [];
  } catch { return []; }
}

export function StoreProvider({ children }) {
  const [members, setMembers] = useState(() => [...initialMembers, ...loadPendingMembers()]);
  const [plans] = useState(initialPlans);
  const [payments, setPayments] = useState(initialPayments);
  const [checkins, setCheckins] = useState(initialCheckins);
  const [equipment, setEquipment] = useState(initialEquipment);
  const [coaches, setCoaches] = useState(initialCoaches);
  const [coachSchedules, setCoachSchedulesState] = useState(initialCoachSchedules);

  const addMember = (m) => {
    const newM = { ...m, id: Date.now(), status: 'active', avatar: `hsl(${Math.random()*360},60%,50%)` };
    setMembers(prev => [newM, ...prev]);
  };

  const updateMember = (id, data) => setMembers(prev => prev.map(m => m.id === id ? { ...m, ...data } : m));
  const deleteMember = (id) => setMembers(prev => prev.filter(m => m.id !== id));

  const addPayment = (p) => setPayments(prev => [{ ...p, id: Date.now() }, ...prev]);
  
  const addCheckin = (memberId) => {
    const member = members.find(m => m.id === memberId);
    if (!member) return false;
    const newCheckin = { id: Date.now(), memberId, memberName: member.name, time: new Date().toISOString(), avatar: member.avatar };
    setCheckins(prev => [newCheckin, ...prev]);
    return true;
  };

  const addEquipment = (e) => setEquipment(prev => [{ ...e, id: Date.now() }, ...prev]);
  const updateEquipment = (id, data) => setEquipment(prev => prev.map(e => e.id === id ? { ...e, ...data } : e));

  const addCoach = (c) => {
    const newC = { ...c, id: Date.now(), avatar: `hsl(${Math.random()*360},60%,50%)` };
    setCoaches(prev => [newC, ...prev]);
  };
  const updateCoach = (id, data) => setCoaches(prev => prev.map(c => c.id === id ? { ...c, ...data } : c));
  const setCoachSchedules = (coachId, newSchedules) => {
    setCoachSchedulesState(prev => [
      ...prev.filter(s => s.coachId !== coachId),
      ...newSchedules,
    ]);
  };

  const value = { members, plans, payments, checkins, equipment, coaches, coachSchedules, addMember, updateMember, deleteMember, addPayment, addCheckin, addEquipment, updateEquipment, addCoach, updateCoach, setCoachSchedules };

  return <StoreContext.Provider value={value}>{children}</StoreContext.Provider>;
}
