@echo off
chcp 65001 >nul
set REGBASE=HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL16.SQLEXPRESS01\MSSQLServer

echo [1/5] Bat TCP/IP...
reg add "%REGBASE%\SuperSocketNetLib\Tcp" /v Enabled /t REG_DWORD /d 1 /f

echo [2/5] Dat cong tinh 1433...
reg add "%REGBASE%\SuperSocketNetLib\Tcp\IPAll" /v TcpPort /t REG_SZ /d 1433 /f
reg add "%REGBASE%\SuperSocketNetLib\Tcp\IPAll" /v TcpDynamicPorts /t REG_SZ /d "" /f

echo [3/5] Bat che do Mixed Authentication...
reg add "%REGBASE%" /v LoginMode /t REG_DWORD /d 2 /f

echo [4/5] Khoi dong lai dich vu SQLEXPRESS01...
net stop "MSSQL$SQLEXPRESS01"
net start "MSSQL$SQLEXPRESS01"

echo [5/5] Bat tai khoan sa va dat mat khau...
sqlcmd -S localhost\SQLEXPRESS01 -E -Q "ALTER LOGIN sa ENABLE; ALTER LOGIN sa WITH PASSWORD='12345678';"

echo.
echo === HOAN TAT CAU HINH ===
echo Kiem tra ket noi sa qua TCP 1433:
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -h -1 -W -Q "SELECT 'KET NOI OK';"
echo.
pause
