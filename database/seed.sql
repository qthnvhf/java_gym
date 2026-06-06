-- ============================================================
-- TwoT Fitness - Seed Data (SQL Server)
-- Dữ liệu mẫu mở rộng để test đầy đủ chức năng
-- Chạy SAU khi đã execute schema.sql
-- ============================================================

USE gym_management;
GO

-- ============================================================
-- THÊM TÀI KHOẢN NHÂN VIÊN
-- ============================================================
INSERT INTO users (username, phone, password, full_name, role, status) VALUES
('staff01@twotfitness.vn', '0909111222', 'staff123', N'Nguyễn Thị Hương', 'staff', 'active'),
('staff02@twotfitness.vn', '0909222333', 'staff123', N'Trần Văn Đạt', 'staff', 'active'),
('manager@twotfitness.vn', '0909333444', 'manager123', N'Lê Minh Quân', 'admin', 'active');
GO

-- ============================================================
-- THÊM HỘI VIÊN (20 hội viên bổ sung)
-- ============================================================
INSERT INTO members (name, email, phone, plan_id, status, join_date, expiry, avatar) VALUES
(N'Nguyễn Thị Hồng',    'hong@email.com',     '0981111001', 1, 'active',  '2026-01-05', '2026-02-05', '#e84393'),
(N'Trần Quốc Bảo',      'bao@email.com',      '0981111002', 2, 'active',  '2026-01-10', '2026-04-10', '#0984e3'),
(N'Lê Thị Mai',          'mai@email.com',      '0981111003', 3, 'active',  '2026-02-01', '2026-08-01', '#00b894'),
(N'Phạm Hoàng Long',     'long@email.com',     '0981111004', 5, 'active',  '2026-02-15', '2026-03-15', '#6c5ce7'),
(N'Hoàng Văn Tùng',      'tung@email.com',     '0981111005', 2, 'expired', '2025-09-01', '2025-12-01', '#fdcb6e'),
(N'Vũ Thị Ngọc',         'ngoc@email.com',     '0981111006', 1, 'active',  '2026-03-20', '2026-04-20', '#e17055'),
(N'Đỗ Minh Khôi',        'khoi@email.com',     '0981111007', 3, 'active',  '2026-03-01', '2026-09-01', '#00cec9'),
(N'Bùi Thị Lan Anh',     'lananh@email.com',   '0981111008', 2, 'active',  '2026-04-05', '2026-07-05', '#a29bfe'),
(N'Ngô Đức Thắng',       'thang@email.com',    '0981111009', 1, 'pending', '2026-05-20', '2026-06-20', '#ffa502'),
(N'Trịnh Thị Yến',       'yen@email.com',      '0981111010', 5, 'active',  '2026-04-10', '2026-05-10', '#ff6b6b'),
(N'Lý Văn Hào',          'hao@email.com',      '0981111011', 2, 'active',  '2026-03-15', '2026-06-15', '#0984e3'),
(N'Đinh Thị Thảo',       'thao@email.com',     '0981111012', 3, 'active',  '2026-02-28', '2026-08-28', '#e84393'),
(N'Cao Minh Trí',        'tri@email.com',      '0981111013', 1, 'expired', '2025-11-10', '2025-12-10', '#fdcb6e'),
(N'Dương Thị Hạnh',      'hanh@email.com',     '0981111014', 2, 'active',  '2026-04-22', '2026-07-22', '#00b894'),
(N'Tô Quang Vinh',       'vinh@email.com',     '0981111015', 5, 'active',  '2026-05-01', '2026-06-01', '#6c5ce7'),
(N'Mai Thị Diệu',        'dieu@email.com',     '0981111016', 1, 'active',  '2026-05-10', '2026-06-10', '#a29bfe'),
(N'Phan Văn Sơn',        'son@email.com',      '0981111017', 3, 'active',  '2026-04-15', '2026-10-15', '#e17055'),
(N'Hồ Thị Kim Ngân',     'ngan@email.com',     '0981111018', 2, 'active',  '2026-05-05', '2026-08-05', '#00cec9'),
(N'Lương Đức Anh',       'ducanh@email.com',   '0981111019', 1, 'pending', '2026-05-25', '2026-06-25', '#ff6b6b'),
(N'Châu Thị Mỹ Linh',   'mylinh@email.com',   '0981111020', 3, 'active',  '2026-03-08', '2026-09-08', '#ffa502');
GO

-- ============================================================
-- THÊM THANH TOÁN (dữ liệu nhiều tháng để test biểu đồ)
-- ============================================================
INSERT INTO payments (member_id, plan_id, amount, method, payment_date, note) VALUES
-- Tháng 1/2026
(1, 2, 800000,  N'Chuyển khoản', '2026-01-05', N'Đăng ký mới'),
(2, 1, 300000,  N'Tiền mặt',     '2026-01-10', N'Đăng ký mới'),
-- Tháng 2/2026
(3, 3, 1400000, N'Chuyển khoản', '2026-02-01', N'Đăng ký mới'),
(4, 5, 1500000, N'Thẻ tín dụng', '2026-02-15', N'Gói PT 1 tháng'),
(5, 2, 800000,  N'Tiền mặt',     '2026-02-28', N'Gia hạn'),
-- Tháng 3/2026
(6, 1, 300000,  N'Tiền mặt',     '2026-03-01', N'Đăng ký mới'),
(7, 3, 1400000, N'Chuyển khoản', '2026-03-08', N'Đăng ký mới'),
(8, 2, 800000,  N'Chuyển khoản', '2026-03-15', N'Đăng ký mới'),
(1, 4, 100000,  N'Tiền mặt',     '2026-03-20', N'Mua thêm 1 buổi PT'),
(3, 4, 100000,  N'Tiền mặt',     '2026-03-22', N'Mua thêm 1 buổi PT'),
-- Tháng 4/2026
(2, 1, 300000,  N'Tiền mặt',     '2026-04-05', N'Gia hạn 1 tháng'),
(5, 2, 800000,  N'Chuyển khoản', '2026-04-10', N'Gia hạn'),
(6, 5, 1500000, N'Thẻ tín dụng', '2026-04-15', N'Nâng cấp gói PT'),
(8, 2, 800000,  N'Tiền mặt',     '2026-04-22', N'Gia hạn'),
-- Tháng 5/2026
(1, 4, 100000,  N'Tiền mặt',     '2026-05-01', N'Mua thêm 1 buổi PT'),
(7, 1, 300000,  N'Chuyển khoản', '2026-05-05', N'Gia hạn'),
(3, 4, 100000,  N'Tiền mặt',     '2026-05-10', N'Mua thêm 1 buổi PT'),
(4, 5, 1500000, N'Chuyển khoản', '2026-05-15', N'Gia hạn PT'),
(6, 1, 300000,  N'Tiền mặt',     '2026-05-20', N'Gia hạn thêm'),
(2, 2, 800000,  N'Thẻ tín dụng', '2026-05-25', N'Nâng cấp gói 3 tháng');
GO

-- ============================================================
-- THÊM THIẾT BỊ
-- ============================================================
INSERT INTO equipment (name, brand, quantity, status, last_maintenance) VALUES
(N'Máy Smith',          'Body Solid',      2,  'good',        '2026-04-10'),
(N'Bóng tập Yoga',     'Reebok',          20, 'good',        '2026-03-01'),
(N'Dây kháng lực',     'TheraBand',       30, 'good',        '2026-02-15'),
(N'Máy đạp chân',      'Technogym',       3,  'good',        '2026-04-25'),
(N'Ghế tập bụng',      'Life Fitness',    4,  'maintenance', '2026-05-10'),
(N'Xà đơn treo tường', 'Rogue',           6,  'good',        '2026-03-20'),
(N'Máy tập vai',       'Hammer Strength', 2,  'good',        '2026-04-15'),
(N'Thảm tập Yoga',     'Manduka',         25, 'good',        '2026-01-20'),
(N'Kettlebell (bộ)',   'Rogue',           10, 'good',        '2026-03-05'),
(N'Máy tập lưng',      'Technogym',       2,  'broken',      '2026-01-10');
GO

-- ============================================================
-- THÊM CHECK-IN (nhiều ngày để test lịch sử)
-- ============================================================

-- Hôm nay
INSERT INTO checkins (member_id, checkin_time) VALUES
(2, DATEADD(HOUR, 6, CAST(CAST(GETDATE() AS DATE) AS DATETIME2))),
(7, DATEADD(HOUR, 7, CAST(CAST(GETDATE() AS DATE) AS DATETIME2))),
(8, DATEADD(HOUR, 8, CAST(CAST(GETDATE() AS DATE) AS DATETIME2)));
GO

-- Hôm qua
INSERT INTO checkins (member_id, checkin_time) VALUES
(1, DATEADD(HOUR, 7, CAST(DATEADD(DAY, -1, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(2, DATEADD(HOUR, 8, CAST(DATEADD(DAY, -1, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(3, DATEADD(HOUR, 9, CAST(DATEADD(DAY, -1, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(5, DATEADD(HOUR, 10, CAST(DATEADD(DAY, -1, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(6, DATEADD(HOUR, 17, CAST(DATEADD(DAY, -1, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(8, DATEADD(HOUR, 18, CAST(DATEADD(DAY, -1, CAST(GETDATE() AS DATE)) AS DATETIME2)));
GO

-- 2 ngày trước
INSERT INTO checkins (member_id, checkin_time) VALUES
(1, DATEADD(HOUR, 6, CAST(DATEADD(DAY, -2, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(3, DATEADD(HOUR, 7, CAST(DATEADD(DAY, -2, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(5, DATEADD(HOUR, 9, CAST(DATEADD(DAY, -2, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(6, DATEADD(HOUR, 16, CAST(DATEADD(DAY, -2, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(7, DATEADD(HOUR, 17, CAST(DATEADD(DAY, -2, CAST(GETDATE() AS DATE)) AS DATETIME2)));
GO

-- 3 ngày trước
INSERT INTO checkins (member_id, checkin_time) VALUES
(2, DATEADD(HOUR, 7, CAST(DATEADD(DAY, -3, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(4, DATEADD(HOUR, 8, CAST(DATEADD(DAY, -3, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(5, DATEADD(HOUR, 9, CAST(DATEADD(DAY, -3, CAST(GETDATE() AS DATE)) AS DATETIME2))),
(8, DATEADD(HOUR, 17, CAST(DATEADD(DAY, -3, CAST(GETDATE() AS DATE)) AS DATETIME2)));
GO

-- ============================================================
-- THÊM HUẤN LUYỆN VIÊN
-- ============================================================
INSERT INTO coaches (name, phone, email, specialty, experience, certifications, bio, status, avatar) VALUES
(N'Nguyễn Hữu Tài',  '0977888999', 'tai.swim@gympro.vn',   N'Bơi lội',       N'6 năm', 'ASCA Level 2',               N'HLV bơi lội chuyên nghiệp, từng huấn luyện đội tuyển tỉnh.',  'active',   '#0984e3'),
(N'Trần Thị Hằng',   '0988999000', 'hang.dance@gympro.vn',  N'Zumba & Dance', N'4 năm', 'Zumba ZIN, AFAA',            N'Chuyên các lớp nhảy năng động, Zumba và K-Pop Dance.',         'active',   '#e84393'),
(N'Lê Quang Huy',    '0999000111', 'huy.mma@gympro.vn',     N'MMA',           N'9 năm', 'BJJ Purple Belt, Muay Thai', N'Võ sĩ MMA chuyên nghiệp, HLV tự vệ và chiến đấu.',            'active',   '#d63031'),
(N'Phạm Thị Trang',  '0900111222', 'trang.rehab@gympro.vn', N'Phục hồi',      N'5 năm', 'NSCA-CSCS, FMS Level 2',     N'Chuyên phục hồi chấn thương thể thao và vật lý trị liệu.',    'inactive', '#636e72');
GO

-- ============================================================
-- QUERY KIỂM TRA DỮ LIỆU
-- ============================================================
SELECT 'users' AS [Table], COUNT(*) AS [Rows] FROM users
UNION ALL SELECT 'plans', COUNT(*) FROM plans
UNION ALL SELECT 'plan_features', COUNT(*) FROM plan_features
UNION ALL SELECT 'members', COUNT(*) FROM members
UNION ALL SELECT 'payments', COUNT(*) FROM payments
UNION ALL SELECT 'checkins', COUNT(*) FROM checkins
UNION ALL SELECT 'equipment', COUNT(*) FROM equipment
UNION ALL SELECT 'coaches', COUNT(*) FROM coaches;
GO
