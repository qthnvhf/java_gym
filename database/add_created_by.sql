-- ============================================================
-- Bổ sung cột created_by (nhân viên tạo) vào các bảng nghiệp vụ
-- ============================================================
USE gym_management;
GO

-- members
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID('members') AND name = 'created_by')
BEGIN
    ALTER TABLE members ADD created_by INT NULL;
    ALTER TABLE members ADD CONSTRAINT FK_members_user FOREIGN KEY (created_by) REFERENCES users(id);
END
GO

-- payments
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID('payments') AND name = 'created_by')
BEGIN
    ALTER TABLE payments ADD created_by INT NULL;
    ALTER TABLE payments ADD CONSTRAINT FK_payments_user FOREIGN KEY (created_by) REFERENCES users(id);
END
GO

-- checkins
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID('checkins') AND name = 'created_by')
BEGIN
    ALTER TABLE checkins ADD created_by INT NULL;
    ALTER TABLE checkins ADD CONSTRAINT FK_checkins_user FOREIGN KEY (created_by) REFERENCES users(id);
END
GO

-- equipment_maintenance
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID('equipment_maintenance') AND name = 'created_by')
BEGIN
    ALTER TABLE equipment_maintenance ADD created_by INT NULL;
    ALTER TABLE equipment_maintenance ADD CONSTRAINT FK_maint_user FOREIGN KEY (created_by) REFERENCES users(id);
END
GO

-- Gán các bản ghi cũ cho tài khoản admin (id=1) làm mặc định
UPDATE members              SET created_by = 1 WHERE created_by IS NULL;
UPDATE payments             SET created_by = 1 WHERE created_by IS NULL;
UPDATE checkins             SET created_by = 1 WHERE created_by IS NULL;
UPDATE equipment_maintenance SET created_by = 1 WHERE created_by IS NULL;
GO

PRINT 'Da them cot created_by vao members, payments, checkins, equipment_maintenance.';
GO
