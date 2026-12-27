@echo off
chcp 65001 >nul
cd /d "%~dp0.."
echo === Bai 6: Khoi dong RMI Server (1099 / export 1100) ===
java -cp "target\classes" vn.edu.ltm.network.rmi.server.RmiServerMain 1099 1100 LabService 127.0.0.1
pause
