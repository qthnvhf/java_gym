@echo off
chcp 65001 >nul
echo === Tim database gym_management tren cac instance ===
echo.
for %%I in (SQLEXPRESS SQLEXPRESS01 SQLEXPRESS02 SQLEXPRESS03) do (
    echo [Instance: %%I]
    sqlcmd -S localhost\%%I -E -h -1 -W -Q "SET NOCOUNT ON; SELECT name FROM sys.databases WHERE name='gym_management';"
    echo.
)
