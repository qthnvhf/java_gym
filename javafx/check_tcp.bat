@echo off
echo === TCP enabled? (1=yes) ===
reg query "HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL16.SQLEXPRESS01\MSSQLServer\SuperSocketNetLib\Tcp" /v Enabled
echo.
echo === IPAll TcpPort (static) ===
reg query "HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL16.SQLEXPRESS01\MSSQLServer\SuperSocketNetLib\Tcp\IPAll" /v TcpPort
echo.
echo === IPAll TcpDynamicPorts ===
reg query "HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL16.SQLEXPRESS01\MSSQLServer\SuperSocketNetLib\Tcp\IPAll" /v TcpDynamicPorts
