@echo off
chcp 65001 >nul
cd /d "%~dp0.."
echo === Bai 4: TCP Basic Client (127.0.0.1:5000) ===
java -cp "target\classes" vn.edu.ltm.network.tcp.BasicOkClient 127.0.0.1 5000
pause
