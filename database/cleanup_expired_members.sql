-- ============================================================
-- Dọn hội viên hết hạn quá 30 ngày.
-- Xóa member + dữ liệu liên quan (memberships, checkins, phân công HLV
-- tự cascade theo FK ON DELETE CASCADE; payments giữ lại, member_id -> NULL).
-- ============================================================
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO
USE gym_management;
GO

IF OBJECT_ID('dbo.sp_cleanup_expired_members', 'P') IS NOT NULL
    DROP PROCEDURE dbo.sp_cleanup_expired_members;
GO
/**
 * Xóa các hội viên có ngày hết hạn hiệu lực < (hôm nay - @days).
 * Ngày hết hạn hiệu lực = COALESCE(members.expiry, MAX(memberships.end_date)).
 * @days: số ngày quá hạn tối đa được giữ lại (mặc định 30).
 * @deleted (OUTPUT): số hội viên đã xóa.
 */
CREATE PROCEDURE dbo.sp_cleanup_expired_members
    @days INT = 30,
    @deleted INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @cutoff DATE = DATEADD(day, -@days, CAST(GETDATE() AS DATE));

    -- Bảng tạm chứa id hội viên cần xóa
    DECLARE @ids TABLE (id INT PRIMARY KEY);
    INSERT INTO @ids (id)
    SELECT m.id
    FROM members m
    WHERE COALESCE(
              m.expiry,
              (SELECT MAX(ms.end_date) FROM memberships ms WHERE ms.member_id = m.id)
          ) < @cutoff;

    -- Xóa (FK ON DELETE CASCADE lo phần memberships/checkins/coach_assignments;
    --      payments có FK SET NULL nên giữ lại lịch sử doanh thu)
    DELETE FROM members WHERE id IN (SELECT id FROM @ids);

    SET @deleted = @@ROWCOUNT;
END
GO

PRINT 'Da tao stored procedure sp_cleanup_expired_members.';
GO
