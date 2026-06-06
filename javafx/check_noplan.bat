@echo off
chcp 65001 >nul
echo === Hoi vien khong co goi active (plan_id NULL) ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT id, name, phone, status FROM members WHERE plan_id IS NULL ORDER BY id;"
echo.
echo === Tong so se bi xoa ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT COUNT(*) AS so_luong FROM members WHERE plan_id IS NULL;"
