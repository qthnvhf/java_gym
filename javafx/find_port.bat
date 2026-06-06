@echo off
chcp 65001 >nul
echo === Kiem tra TCP port cua SQLEXPRESS01 ===
sqlcmd -S localhost\SQLEXPRESS01 -E -h -1 -W -Q "SET NOCOUNT ON; SELECT local_tcp_port FROM sys.dm_exec_connections WHERE session_id = @@SPID;"
echo.
echo === Kiem tra SQL Auth (sa) ===
sqlcmd -S localhost\SQLEXPRESS01 -U sa -P 12345678 -h -1 -W -Q "SET NOCOUNT ON; SELECT 'sa_login_ok';"
