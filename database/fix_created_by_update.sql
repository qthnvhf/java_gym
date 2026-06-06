SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO
USE gym_management;
GO
UPDATE members              SET created_by = 1 WHERE created_by IS NULL;
UPDATE payments             SET created_by = 1 WHERE created_by IS NULL;
UPDATE checkins             SET created_by = 1 WHERE created_by IS NULL;
UPDATE equipment_maintenance SET created_by = 1 WHERE created_by IS NULL;
GO
PRINT 'Da gan created_by=1 cho cac ban ghi cu.';
GO
