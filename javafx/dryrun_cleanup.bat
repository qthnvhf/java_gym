@echo off
chcp 65001 >nul
echo === Hom nay ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT CAST(GETDATE() AS DATE) AS today;"
echo.
echo === Member het han qua 30 ngay (SE BI XOA) ===
echo (ngay het han hieu luc = COALESCE(members.expiry, membership end_date moi nhat))
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT m.id, m.name, m.phone, m.status, COALESCE(m.expiry, (SELECT MAX(ms.end_date) FROM memberships ms WHERE ms.member_id=m.id)) AS effective_expiry FROM members m WHERE COALESCE(m.expiry, (SELECT MAX(ms.end_date) FROM memberships ms WHERE ms.member_id=m.id)) < DATEADD(day,-30,CAST(GETDATE() AS DATE)) ORDER BY effective_expiry;"
echo.
echo === Tong so se bi xoa ===
sqlcmd -S tcp:localhost,1433 -U sa -P 12345678 -d gym_management -W -Q "SET NOCOUNT ON; SELECT COUNT(*) AS so_luong FROM members m WHERE COALESCE(m.expiry, (SELECT MAX(ms.end_date) FROM memberships ms WHERE ms.member_id=m.id)) < DATEADD(day,-30,CAST(GETDATE() AS DATE));"
