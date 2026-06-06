-- ============================================================
-- Đồng bộ members.plan_id / expiry / status TỪ bảng memberships
-- memberships = nguồn sự thật; members.(plan_id, expiry) = cache.
-- Trigger đảm bảo 2 nơi không bao giờ lệch nhau.
-- ============================================================
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO
USE gym_management;
GO

-- ---- 1) Stored procedure đồng bộ 1 hội viên theo membership mới nhất ----
IF OBJECT_ID('dbo.sp_sync_member_plan', 'P') IS NOT NULL
    DROP PROCEDURE dbo.sp_sync_member_plan;
GO
CREATE PROCEDURE dbo.sp_sync_member_plan
AS
BEGIN
    SET NOCOUNT ON;
    -- Cập nhật mỗi hội viên theo membership 'active' mới nhất (start_date lớn nhất)
    UPDATE m
    SET m.plan_id = latest.plan_id,
        m.expiry  = latest.end_date,
        m.status  = CASE
                        WHEN latest.id IS NULL THEN m.status
                        WHEN latest.end_date IS NOT NULL AND latest.end_date < CAST(GETDATE() AS DATE) THEN 'expired'
                        ELSE 'active'
                    END
    FROM members m
    OUTER APPLY (
        SELECT TOP 1 ms.id, ms.plan_id, ms.end_date
        FROM memberships ms
        WHERE ms.member_id = m.id AND ms.status = 'active'
        ORDER BY ms.start_date DESC, ms.id DESC
    ) latest;
END
GO

-- ---- 2) Trigger tự đồng bộ khi memberships thay đổi ----
IF OBJECT_ID('dbo.trg_memberships_sync', 'TR') IS NOT NULL
    DROP TRIGGER dbo.trg_memberships_sync;
GO
CREATE TRIGGER dbo.trg_memberships_sync
ON memberships
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    -- Lấy danh sách member_id bị ảnh hưởng (từ inserted và deleted)
    UPDATE m
    SET m.plan_id = latest.plan_id,
        m.expiry  = latest.end_date,
        m.status  = CASE
                        WHEN latest.id IS NULL THEN m.status
                        WHEN latest.end_date IS NOT NULL AND latest.end_date < CAST(GETDATE() AS DATE) THEN 'expired'
                        ELSE 'active'
                    END
    FROM members m
    INNER JOIN (
        SELECT member_id FROM inserted
        UNION
        SELECT member_id FROM deleted
    ) affected ON m.id = affected.member_id
    OUTER APPLY (
        SELECT TOP 1 ms.id, ms.plan_id, ms.end_date
        FROM memberships ms
        WHERE ms.member_id = m.id AND ms.status = 'active'
        ORDER BY ms.start_date DESC, ms.id DESC
    ) latest;
END
GO

-- ---- 3) Chạy đồng bộ ngay để chữa các lệch hiện có ----
EXEC dbo.sp_sync_member_plan;
GO

PRINT 'Da tao trigger dong bo va sync du lieu members <- memberships.';
GO
