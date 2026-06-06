SET QUOTED_IDENTIFIER ON;
GO
USE gym_management;
GO
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'uq_active_assignment')
    CREATE UNIQUE INDEX uq_active_assignment ON coach_assignments(coach_id, member_id, status)
        WHERE status = 'active';
GO
PRINT 'Da tao filtered index uq_active_assignment.';
GO
