@echo off
chcp 65001 >nul
cd /d "%~dp0.."
echo === Bai 4: TCP Basic Server (port 5000) ===
java -cp "target\classes" vn.edu.ltm.network.tcp.BasicOkServer 5000
pause
