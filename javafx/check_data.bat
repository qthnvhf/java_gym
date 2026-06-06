@echo off
chcp 65001 >nul
echo === So luong ban ghi trong DB ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT 'members', COUNT(*) FROM members UNION ALL SELECT 'payments', COUNT(*) FROM payments UNION ALL SELECT 'users', COUNT(*) FROM users;"
echo.
echo === 5 hoi vien moi nhat ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT TOP 5 id, name, phone FROM members ORDER BY id DESC;"
