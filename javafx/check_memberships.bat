@echo off
chcp 65001 >nul
echo === Tong so luot dang ky goi ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT COUNT(*) AS total FROM memberships;"
echo.
echo === 8 luot dang ky moi nhat ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT TOP 8 ms.id, m.name AS hoi_vien, p.name AS goi, ms.start_date, ms.end_date, ms.status FROM memberships ms JOIN members m ON ms.member_id=m.id JOIN plans p ON ms.plan_id=p.id ORDER BY ms.id DESC;"
