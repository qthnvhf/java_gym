@echo off
chcp 65001 >nul
echo === Test ket noi TCP 1433 voi tai khoan sa ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -h -1 -W -Q "SET NOCOUNT ON; SELECT 'members=' + CAST(COUNT(*) AS VARCHAR) FROM members;"
