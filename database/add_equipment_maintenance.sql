-- ============================================================
-- Bổ sung bảng EQUIPMENT_MAINTENANCE vào database đang chạy
-- ============================================================
USE gym_management;
GO

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'equipment_maintenance')
CREATE TABLE equipment_maintenance (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    equipment_id    INT NOT NULL,
    maintenance_date DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    type            NVARCHAR(20) NOT NULL DEFAULT 'routine' CHECK (type IN ('routine', 'repair', 'inspection')),
    technician      NVARCHAR(150) NULL,
    cost            BIGINT NOT NULL DEFAULT 0,
    description     NVARCHAR(500) NULL,
    next_due_date   DATE NULL,
    status_after    NVARCHAR(15) NULL CHECK (status_after IN ('good', 'maintenance', 'broken')),
    created_at      DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_maint_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id) ON DELETE CASCADE
);
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'idx_maint_equipment')
    CREATE INDEX idx_maint_equipment ON equipment_maintenance(equipment_id);
GO
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'idx_maint_date')
    CREATE INDEX idx_maint_date ON equipment_maintenance(maintenance_date);
GO

-- Khởi tạo lịch sử bảo trì từ dữ liệu equipment hiện có (nếu bảng trống)
IF NOT EXISTS (SELECT 1 FROM equipment_maintenance)
INSERT INTO equipment_maintenance (equipment_id, maintenance_date, type, technician, cost, description, status_after)
SELECT e.id, COALESCE(e.last_maintenance, CAST(GETDATE() AS DATE)),
       CASE WHEN e.status = 'broken' THEN 'repair'
            WHEN e.status = 'maintenance' THEN 'repair'
            ELSE 'routine' END,
       N'Khởi tạo hệ thống', 0,
       N'Bản ghi bảo trì khởi tạo từ dữ liệu thiết bị',
       e.status
FROM equipment e;
GO

PRINT 'Da them bang equipment_maintenance va khoi tao du lieu.';
GO
