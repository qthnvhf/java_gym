@echo off
chcp 65001 >nul
echo === So sanh: members hết hạn vs memberships cua ho ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT m.id, m.name, m.status, m.plan_id AS m_plan, m.expiry AS m_expiry, (SELECT COUNT(*) FROM memberships ms WHERE ms.member_id=m.id) AS total_ms, (SELECT COUNT(*) FROM memberships ms WHERE ms.member_id=m.id AND ms.status='active') AS active_ms FROM members m WHERE m.status='expired' OR m.plan_id IS NULL ORDER BY m.id;"
