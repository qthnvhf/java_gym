@echo off
chcp 65001 >nul
echo === Danh sach tai khoan trong bang users ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT id, username, phone, full_name, role FROM users ORDER BY id;"
