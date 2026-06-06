@echo off
chcp 65001 >nul
echo === Chay don hoi vien het han > 30 ngay ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; DECLARE @d INT; EXEC dbo.sp_cleanup_expired_members @days=30, @deleted=@d OUTPUT; SELECT @d AS so_da_xoa;"
echo.
echo === Con lai bao nhieu hoi vien ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT COUNT(*) AS con_lai FROM members;"
