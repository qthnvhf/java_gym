@echo off
chcp 65001 >nul
echo === 1. Auth mode (1=Windows only, 0=Mixed) ===
sqlcmd -S localhost\SQLEXPRESS01 -E -h -1 -W -Q "SET NOCOUNT ON; EXEC xp_instance_regread N'HKEY_LOCAL_MACHINE', N'Software\Microsoft\MSSQLServer\MSSQLServer', N'LoginMode';"
echo.
echo === 2. Instance registry ID ===
reg query "HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\Instance Names\SQL" /v SQLEXPRESS01
echo.
echo === 3. sa account status ===
sqlcmd -S localhost\SQLEXPRESS01 -E -h -1 -W -Q "SET NOCOUNT ON; SELECT name, is_disabled FROM sys.sql_logins WHERE name='sa';"
