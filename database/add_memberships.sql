-- ============================================================
-- Bổ sung bảng trung gian MEMBERSHIPS vào database đang chạy
-- Chạy script này nếu DB đã được tạo từ schema.sql phiên bản cũ
-- ============================================================
USE gym_management;
GO

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'memberships')
CREATE TABLE memberships (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    member_id   INT NOT NULL,
    plan_id     INT NOT NULL,
    start_date  DATE NOT NULL,
    end_date    DATE NULL,
    price       BIGINT NOT NULL DEFAULT 0,
    status      NVARCHAR(12) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'expired', 'cancelled')),
    payment_id  INT NULL,
    note        NVARCHAR(255) NULL,
    created_at  DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_memberships_members FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE,
    CONSTRAINT FK_memberships_plans FOREIGN KEY (plan_id) REFERENCES plans(id),
    CONSTRAINT FK_memberships_payments FOREIGN KEY (payment_id) REFERENCES payments(id)
);
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'idx_memberships_member')
    CREATE INDEX idx_memberships_member ON memberships(member_id);
GO

-- Tạo lịch sử đăng ký từ dữ liệu members hiện có (chỉ chạy nếu bảng đang trống)
IF NOT EXISTS (SELECT 1 FROM memberships)
INSERT INTO memberships (member_id, plan_id, start_date, end_date, price, status, note)
SELECT m.id, m.plan_id, m.join_date, m.expiry,
       COALESCE(p.price, 0),
       CASE WHEN m.status = 'expired' THEN 'expired' ELSE 'active' END,
       N'Khởi tạo từ dữ liệu hội viên'
FROM members m
LEFT JOIN plans p ON m.plan_id = p.id
WHERE m.plan_id IS NOT NULL;
GO

PRINT 'Da them bang memberships va khoi tao du lieu.';
GO
