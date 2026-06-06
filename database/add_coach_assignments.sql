-- ============================================================
-- Bổ sung bảng trung gian COACH_ASSIGNMENTS vào database đang chạy
-- ============================================================
USE gym_management;
GO

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'coach_assignments')
CREATE TABLE coach_assignments (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    coach_id     INT NOT NULL,
    member_id    INT NOT NULL,
    schedule     NVARCHAR(100) NULL,
    start_date   DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    end_date     DATE NULL,
    status       NVARCHAR(12) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'paused', 'ended')),
    note         NVARCHAR(255) NULL,
    created_at   DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_assign_coach FOREIGN KEY (coach_id) REFERENCES coaches(id) ON DELETE CASCADE,
    CONSTRAINT FK_assign_member FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'uq_active_assignment')
    CREATE UNIQUE INDEX uq_active_assignment ON coach_assignments(coach_id, member_id, status)
        WHERE status = 'active';
GO
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'idx_assign_coach')
    CREATE INDEX idx_assign_coach ON coach_assignments(coach_id);
GO
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'idx_assign_member')
    CREATE INDEX idx_assign_member ON coach_assignments(member_id);
GO

-- Dữ liệu mẫu (chỉ chạy nếu bảng trống và có đủ coach/member id tương ứng)
IF NOT EXISTS (SELECT 1 FROM coach_assignments)
INSERT INTO coach_assignments (coach_id, member_id, schedule, start_date, status, note) VALUES
(1, 1, N'Thứ 2,4,6 - 18:00', '2026-01-20', 'active', N'Tập tăng cơ giảm mỡ'),
(1, 3, N'Thứ 3,5 - 19:00',   '2026-03-12', 'active', N'Giáo án cá nhân'),
(2, 5, N'Thứ 7 - 08:00',     '2026-04-02', 'active', N'Lớp Yoga trị liệu'),
(3, 6, N'Thứ 3,5 - 17:00',   '2026-03-26', 'active', N'Huấn luyện Boxing'),
(4, 8, N'Thứ 2,4 - 06:00',   '2026-04-19', 'active', N'CrossFit nâng cao');
GO

PRINT 'Da them bang coach_assignments va du lieu mau.';
GO
