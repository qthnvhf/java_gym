@echo off
chcp 65001 >nul
echo === Kiem tra dong bo members vs memberships (active moi nhat) ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT TOP 10 m.id, m.name, m.plan_id AS member_plan, ms.plan_id AS active_membership_plan, m.expiry AS member_expiry, ms.end_date AS membership_end FROM members m OUTER APPLY (SELECT TOP 1 plan_id, end_date FROM memberships WHERE member_id=m.id AND status='active' ORDER BY start_date DESC, id DESC) ms ORDER BY m.id;"
echo.
echo === So dong lech (neu co) ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT COUNT(*) AS so_dong_lech FROM members m OUTER APPLY (SELECT TOP 1 plan_id FROM memberships WHERE member_id=m.id AND status='active' ORDER BY start_date DESC, id DESC) ms WHERE ms.plan_id IS NOT NULL AND m.plan_id <> ms.plan_id;"
