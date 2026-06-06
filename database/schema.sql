-- ============================================================
-- TwoT Fitness - Database Schema (SQL Server)
-- Database: gym_management
-- ============================================================

-- Tạo database
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'gym_management')
    CREATE DATABASE gym_management;
GO

USE gym_management;
GO

-- ============================================================
-- 1. BẢNG USERS (Tài khoản đăng nhập hệ thống)
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'users')
CREATE TABLE users (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    username    NVARCHAR(100) NOT NULL UNIQUE,
    phone       NVARCHAR(20) NULL,
    password    NVARCHAR(255) NOT NULL,
    full_name   NVARCHAR(150) NULL,
    role        NVARCHAR(10) NOT NULL DEFAULT 'staff' CHECK (role IN ('admin', 'staff')),
    status      NVARCHAR(10) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'inactive')),
    created_at  DATETIME2 DEFAULT GETDATE(),
    updated_at  DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================================
-- 2. BẢNG PLANS (Gói tập)
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'plans')
CREATE TABLE plans (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    name        NVARCHAR(100) NOT NULL,
    price       BIGINT NOT NULL DEFAULT 0,
    duration    INT NOT NULL DEFAULT 0,              -- Số tháng (0 = theo buổi)
    category    NVARCHAR(20) NOT NULL DEFAULT 'individual' CHECK (category IN ('individual', 'pt')),
    unit        NVARCHAR(20) DEFAULT N'tháng',
    color       NVARCHAR(20) DEFAULT '#6c5ce7',
    popular     BIT NOT NULL DEFAULT 0,
    status      NVARCHAR(10) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'inactive')),
    created_at  DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================================
-- 3. BẢNG PLAN_FEATURES (Tiện ích của từng gói tập)
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'plan_features')
CREATE TABLE plan_features (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    plan_id     INT NOT NULL,
    feature     NVARCHAR(255) NOT NULL,
    CONSTRAINT FK_plan_features_plans FOREIGN KEY (plan_id) REFERENCES plans(id) ON DELETE CASCADE
);
GO

-- ============================================================
-- 4. BẢNG MEMBERS (Hội viên)
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'members')
CREATE TABLE members (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    name        NVARCHAR(150) NOT NULL,
    email       NVARCHAR(150) NULL,
    phone       NVARCHAR(20) NOT NULL,
    plan_id     INT NULL,
    status      NVARCHAR(10) NOT NULL DEFAULT 'pending' CHECK (status IN ('active', 'expired', 'pending')),
    join_date   DATE NOT NULL,
    expiry      DATE NULL,
    avatar      NVARCHAR(50) NULL,
    gender      NVARCHAR(10) DEFAULT 'male' CHECK (gender IN ('male', 'female', 'other')),
    created_by  INT NULL,
    created_at  DATETIME2 DEFAULT GETDATE(),
    updated_at  DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_members_plans FOREIGN KEY (plan_id) REFERENCES plans(id) ON DELETE SET NULL,
    CONSTRAINT FK_members_user FOREIGN KEY (created_by) REFERENCES users(id)
);
GO

-- Index tìm kiếm nhanh theo SĐT
CREATE INDEX idx_members_phone ON members(phone);
GO

-- ============================================================
-- 5. BẢNG PAYMENTS (Thanh toán)
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'payments')
CREATE TABLE payments (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    member_id       INT NULL,
    plan_id         INT NULL,
    amount          BIGINT NOT NULL DEFAULT 0,
    method          NVARCHAR(50) NOT NULL DEFAULT N'Tiền mặt',   -- Tiền mặt, Chuyển khoản, Thẻ tín dụng
    payment_date    DATE NOT NULL,
    note            NVARCHAR(255) NULL,
    created_by      INT NULL,
    created_at      DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_payments_members FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE SET NULL,
    CONSTRAINT FK_payments_plans FOREIGN KEY (plan_id) REFERENCES plans(id) ON DELETE SET NULL,
    CONSTRAINT FK_payments_user FOREIGN KEY (created_by) REFERENCES users(id)
);
GO

-- Index truy vấn theo ngày thanh toán
CREATE INDEX idx_payments_date ON payments(payment_date);
GO

-- ============================================================
-- 6. BẢNG CHECKINS (Điểm danh)
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'checkins')
CREATE TABLE checkins (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    member_id       INT NOT NULL,
    checkin_time    DATETIME2 DEFAULT GETDATE(),
    checkin_date    AS CAST(checkin_time AS DATE) PERSISTED,
    created_by      INT NULL,
    CONSTRAINT FK_checkins_members FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE,
    CONSTRAINT FK_checkins_user FOREIGN KEY (created_by) REFERENCES users(id)
);
GO

-- Mỗi hội viên chỉ check-in 1 lần/ngày
CREATE UNIQUE INDEX uq_member_day ON checkins(member_id, checkin_date);
GO

-- Index truy vấn check-in theo ngày
CREATE INDEX idx_checkins_time ON checkins(checkin_time);
GO

-- ============================================================
-- 7. BẢNG EQUIPMENT (Thiết bị)
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'equipment')
CREATE TABLE equipment (
    id                  INT IDENTITY(1,1) PRIMARY KEY,
    name                NVARCHAR(150) NOT NULL,
    brand               NVARCHAR(100) NULL,
    quantity            INT NOT NULL DEFAULT 1,
    status              NVARCHAR(15) NOT NULL DEFAULT 'good' CHECK (status IN ('good', 'maintenance', 'broken')),
    last_maintenance    DATE NULL,
    created_at          DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================================
-- 8. BẢNG COACHES (Huấn luyện viên)
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'coaches')
CREATE TABLE coaches (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    name            NVARCHAR(150) NOT NULL,
    phone           NVARCHAR(20) NULL,
    email           NVARCHAR(150) NULL,
    specialty       NVARCHAR(100) NULL,
    experience      NVARCHAR(50) NULL,
    certifications  NVARCHAR(255) NULL,
    bio             NVARCHAR(MAX) NULL,
    status          NVARCHAR(10) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'inactive')),
    avatar          NVARCHAR(50) NULL,
    created_at      DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================================
-- 9. BẢNG MEMBERSHIPS (Lịch sử đăng ký gói - bảng trung gian)
--    Mỗi dòng = 1 lần hội viên đăng ký / gia hạn một gói tập
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'memberships')
CREATE TABLE memberships (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    member_id   INT NOT NULL,
    plan_id     INT NOT NULL,
    start_date  DATE NOT NULL,
    end_date    DATE NULL,
    price       BIGINT NOT NULL DEFAULT 0,
    status      NVARCHAR(12) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'expired', 'cancelled')),
    payment_id  INT NULL,                      -- liên kết tới giao dịch thanh toán tương ứng
    note        NVARCHAR(255) NULL,
    created_at  DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_memberships_members FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE,
    CONSTRAINT FK_memberships_plans FOREIGN KEY (plan_id) REFERENCES plans(id),
    CONSTRAINT FK_memberships_payments FOREIGN KEY (payment_id) REFERENCES payments(id)
);
GO

-- Index truy vấn lịch sử gói theo hội viên
CREATE INDEX idx_memberships_member ON memberships(member_id);
GO

-- ============================================================
-- 10. BẢNG COACH_ASSIGNMENTS (Phân công HLV - bảng trung gian)
--     Mỗi dòng = 1 HLV phụ trách 1 hội viên, kèm lịch tập
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'coach_assignments')
CREATE TABLE coach_assignments (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    coach_id     INT NOT NULL,
    member_id    INT NOT NULL,
    schedule     NVARCHAR(100) NULL,          -- VD: "Thứ 2,4,6 - 18:00"
    start_date   DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    end_date     DATE NULL,
    status       NVARCHAR(12) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'paused', 'ended')),
    note         NVARCHAR(255) NULL,
    created_at   DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_assign_coach FOREIGN KEY (coach_id) REFERENCES coaches(id) ON DELETE CASCADE,
    CONSTRAINT FK_assign_member FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);
GO

-- Một hội viên chỉ có 1 phân công active với 1 HLV tại 1 thời điểm
CREATE UNIQUE INDEX uq_active_assignment ON coach_assignments(coach_id, member_id, status)
    WHERE status = 'active';
GO

CREATE INDEX idx_assign_coach ON coach_assignments(coach_id);
GO
CREATE INDEX idx_assign_member ON coach_assignments(member_id);
GO

-- ============================================================
-- 11. BẢNG EQUIPMENT_MAINTENANCE (Lịch sử bảo trì thiết bị - 1:N)
--     Mỗi dòng = 1 lần bảo trì/sửa chữa của một thiết bị
-- ============================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'equipment_maintenance')
CREATE TABLE equipment_maintenance (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    equipment_id    INT NOT NULL,
    maintenance_date DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    type            NVARCHAR(20) NOT NULL DEFAULT 'routine' CHECK (type IN ('routine', 'repair', 'inspection')),
    technician      NVARCHAR(150) NULL,           -- người phụ trách bảo trì
    cost            BIGINT NOT NULL DEFAULT 0,
    description     NVARCHAR(500) NULL,
    next_due_date   DATE NULL,                     -- lần bảo trì kế tiếp dự kiến
    status_after    NVARCHAR(15) NULL CHECK (status_after IN ('good', 'maintenance', 'broken')),
    created_by      INT NULL,
    created_at      DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_maint_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id) ON DELETE CASCADE,
    CONSTRAINT FK_maint_user FOREIGN KEY (created_by) REFERENCES users(id)
);
GO

CREATE INDEX idx_maint_equipment ON equipment_maintenance(equipment_id);
GO
CREATE INDEX idx_maint_date ON equipment_maintenance(maintenance_date);
GO

-- ============================================================
-- 12. DỮ LIỆU MẪU
-- ============================================================

-- Tài khoản admin mặc định
SET IDENTITY_INSERT users ON;
INSERT INTO users (id, username, phone, password, full_name, role, status) VALUES
(1, 'admin@twotfitness.vn', '0901234567', 'admin123', N'Admin TwoT Fitness', 'admin', 'active');
SET IDENTITY_INSERT users OFF;
GO

-- Gói tập
SET IDENTITY_INSERT plans ON;
INSERT INTO plans (id, name, price, duration, category, unit, color, popular) VALUES
(1, N'1 Tháng',    300000,  1, 'individual', N'tháng', '#00cec9', 0),
(2, N'3 Tháng',    800000,  3, 'individual', N'tháng', '#6c5ce7', 1),
(3, N'6 Tháng',    1400000, 6, 'individual', N'tháng', '#ffa502', 0),
(4, N'1 Buổi',     100000,  0, 'pt',         N'buổi',  '#ff6b6b', 0),
(5, N'1 Tháng PT', 1500000, 1, 'pt',         N'tháng', '#e17055', 1);
SET IDENTITY_INSERT plans OFF;
GO

-- Tiện ích gói tập
INSERT INTO plan_features (plan_id, feature) VALUES
(1, N'Phòng tập chính'),
(1, N'Tủ khóa cá nhân'),
(1, N'Nước uống miễn phí'),
(2, N'Phòng tập chính'),
(2, N'Tủ khóa cá nhân'),
(2, N'Nước uống miễn phí'),
(2, N'Yoga & Cardio'),
(3, N'Phòng tập chính'),
(3, N'Tủ khóa cá nhân'),
(3, N'Nước uống miễn phí'),
(3, N'Yoga & Cardio'),
(3, N'Xông hơi'),
(4, N'1 buổi tập cùng PT'),
(4, N'Tư vấn dinh dưỡng'),
(4, N'Lên giáo án cá nhân'),
(5, N'PT cá nhân không giới hạn'),
(5, N'Tư vấn dinh dưỡng'),
(5, N'Lên giáo án cá nhân'),
(5, N'Theo dõi tiến độ'),
(5, N'Hỗ trợ 24/7');
GO

-- Hội viên mẫu
SET IDENTITY_INSERT members ON;
INSERT INTO members (id, name, email, phone, plan_id, status, join_date, expiry, avatar) VALUES
(1, N'Nguyễn Văn An',    'an@email.com',    '0901234567', 2, 'active',  '2026-01-15', '2026-07-15', '#6c5ce7'),
(2, N'Trần Thị Bình',    'binh@email.com',  '0912345678', 1, 'active',  '2026-02-20', '2026-05-20', '#00cec9'),
(3, N'Lê Hoàng Cường',   'cuong@email.com', '0923456789', 3, 'active',  '2026-03-10', '2026-09-10', '#ffa502'),
(4, N'Phạm Minh Đức',    'duc@email.com',   '0934567890', 1, 'expired', '2025-10-05', '2026-01-05', '#ff6b6b'),
(5, N'Hoàng Thị Em',     'em@email.com',    '0945678901', 2, 'active',  '2026-04-01', '2026-10-01', '#a29bfe'),
(6, N'Võ Quốc Phong',    'phong@email.com', '0956789012', 3, 'active',  '2026-03-25', '2026-09-25', '#0984e3'),
(7, N'Đặng Thanh Giang', 'giang@email.com', '0967890123', 1, 'pending', '2026-05-10', '2026-08-10', '#e17055'),
(8, N'Bùi Văn Hải',      'hai@email.com',   '0978901234', 2, 'active',  '2026-04-18', '2026-10-18', '#00b894');
SET IDENTITY_INSERT members OFF;
GO

-- Thanh toán mẫu
INSERT INTO payments (member_id, plan_id, amount, method, payment_date, note) VALUES
(1, 2, 800000,  N'Chuyển khoản', '2026-01-15', N'Thanh toán gói 3 Tháng'),
(2, 1, 300000,  N'Tiền mặt',     '2026-02-20', N'Thanh toán gói 1 Tháng'),
(3, 3, 1400000, N'Chuyển khoản', '2026-03-10', N'Thanh toán gói 6 Tháng'),
(5, 2, 800000,  N'Thẻ tín dụng', '2026-04-01', N'Thanh toán gói 3 Tháng'),
(6, 3, 1400000, N'Chuyển khoản', '2026-03-25', N'Thanh toán gói 6 Tháng'),
(8, 2, 800000,  N'Tiền mặt',     '2026-04-18', N'Thanh toán gói 3 Tháng');
GO

-- Thiết bị mẫu
INSERT INTO equipment (name, brand, quantity, status, last_maintenance) VALUES
(N'Máy chạy bộ',    'Life Fitness',    8,  'good',        '2026-04-01'),
(N'Tạ đơn (bộ)',    'Rogue',           15, 'good',        '2026-03-15'),
(N'Máy kéo cáp',    'Technogym',       4,  'maintenance', '2026-05-05'),
(N'Ghế đẩy ngực',   'Hammer Strength', 3,  'good',        '2026-04-20'),
(N'Xe đạp tập',     'Schwinn',         6,  'good',        '2026-03-28'),
(N'Máy Elliptical', 'Precor',          4,  'broken',      '2026-02-10');
GO

-- Huấn luyện viên mẫu
INSERT INTO coaches (name, phone, email, specialty, experience, certifications, bio, status, avatar) VALUES
(N'Trần Minh Tuấn', '0911222333', 'tuan.pt@gympro.vn',     N'Gym & Tạ',  N'7 năm', 'ACE-CPT, NASM',              N'Chuyên gia tăng cơ giảm mỡ, từng thi đấu thể hình quốc gia.', 'active',   '#6c5ce7'),
(N'Nguyễn Thị Lan', '0922333444', 'lan.yoga@gympro.vn',    N'Yoga',      N'5 năm', 'RYT-500, Yoga Alliance',     N'Giảng viên Yoga trị liệu, chuyên Hatha và Vinyasa Flow.',       'active',   '#00cec9'),
(N'Lê Văn Hùng',    '0933444555', 'hung.box@gympro.vn',    N'Boxing',    N'8 năm', 'ISSA, Boxing Coach Level 3', N'Cựu võ sĩ boxing chuyên nghiệp, HLV đội tuyển trẻ.',           'active',   '#ff6b6b'),
(N'Phạm Anh Đức',   '0944555666', 'duc.cf@gympro.vn',      N'CrossFit',  N'4 năm', 'CrossFit L2, CSCS',          N'HLV CrossFit đam mê, chuyên luyện sức bền và thể lực.',        'active',   '#ffa502'),
(N'Vũ Thị Mai',     '0955666777', 'mai.pilates@gympro.vn', N'Pilates',   N'6 năm', 'PMA-CPT, Stott Pilates',     N'Chuyên Pilates phục hồi chấn thương và tăng flexibility.',      'active',   '#a29bfe'),
(N'Hoàng Đình Nam', '0966777888', 'nam.cardio@gympro.vn',  N'Cardio',    N'3 năm', 'ACE-GFI',                    N'HLV Cardio năng động, chuyên các lớp HIIT và Zumba.',           'inactive', '#e17055');
GO

-- Check-in mẫu (hôm nay)
INSERT INTO checkins (member_id) VALUES (1), (3), (5), (6);
GO

-- Lịch sử đăng ký gói mẫu (khớp với members + payments ở trên)
INSERT INTO memberships (member_id, plan_id, start_date, end_date, price, status, note) VALUES
(1, 2, '2026-01-15', '2026-07-15', 800000,  'active',  N'Đăng ký gói 3 Tháng'),
(2, 1, '2026-02-20', '2026-05-20', 300000,  'active',  N'Đăng ký gói 1 Tháng'),
(3, 3, '2026-03-10', '2026-09-10', 1400000, 'active',  N'Đăng ký gói 6 Tháng'),
(4, 1, '2025-10-05', '2026-01-05', 300000,  'expired', N'Gói đã hết hạn'),
(5, 2, '2026-04-01', '2026-10-01', 800000,  'active',  N'Đăng ký gói 3 Tháng'),
(6, 3, '2026-03-25', '2026-09-25', 1400000, 'active',  N'Đăng ký gói 6 Tháng'),
(7, 1, '2026-05-10', '2026-08-10', 300000,  'active',  N'Đăng ký gói 1 Tháng'),
(8, 2, '2026-04-18', '2026-10-18', 800000,  'active',  N'Đăng ký gói 3 Tháng');
GO

-- Phân công HLV - hội viên mẫu (HLV nào phụ trách hội viên nào)
INSERT INTO coach_assignments (coach_id, member_id, schedule, start_date, status, note) VALUES
(1, 1, N'Thứ 2,4,6 - 18:00', '2026-01-20', 'active', N'Tập tăng cơ giảm mỡ'),
(1, 3, N'Thứ 3,5 - 19:00',   '2026-03-12', 'active', N'Giáo án cá nhân'),
(2, 5, N'Thứ 7 - 08:00',     '2026-04-02', 'active', N'Lớp Yoga trị liệu'),
(3, 6, N'Thứ 3,5 - 17:00',   '2026-03-26', 'active', N'Huấn luyện Boxing'),
(4, 8, N'Thứ 2,4 - 06:00',   '2026-04-19', 'active', N'CrossFit nâng cao'),
(1, 4, N'Thứ 6 - 20:00',     '2025-10-10', 'ended',  N'Đã kết thúc gói PT');
GO

-- Lịch sử bảo trì thiết bị mẫu (khớp với equipment id 1-6)
INSERT INTO equipment_maintenance (equipment_id, maintenance_date, type, technician, cost, description, next_due_date, status_after) VALUES
(1, '2026-04-01', 'routine',    N'Nguyễn Văn Kỹ',  200000,  N'Tra dầu băng tải, kiểm tra motor',       '2026-07-01', 'good'),
(2, '2026-03-15', 'inspection', N'Trần Bảo Trì',   0,       N'Kiểm tra định kỳ tạ và giá đỡ',          '2026-06-15', 'good'),
(3, '2026-05-05', 'repair',     N'Lê Sửa Chữa',    850000,  N'Thay dây cáp bị mòn, đang chờ linh kiện', '2026-05-20', 'maintenance'),
(4, '2026-04-20', 'routine',    N'Nguyễn Văn Kỹ',  150000,  N'Siết bu-lông, vệ sinh ghế',              '2026-07-20', 'good'),
(5, '2026-03-28', 'routine',    N'Trần Bảo Trì',   180000,  N'Kiểm tra phanh từ và bàn đạp',           '2026-06-28', 'good'),
(6, '2026-02-10', 'repair',     N'Lê Sửa Chữa',    1200000, N'Hỏng bảng điều khiển, cần thay mới',     '2026-03-10', 'broken'),
(6, '2026-04-15', 'inspection', N'Lê Sửa Chữa',    0,       N'Đánh giá khả năng sửa, đề xuất thanh lý', NULL,        'broken');
GO
