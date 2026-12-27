@echo off
chcp 65001 >nul
cd /d "%~dp0.."
echo === Bai 5: UDP Pong Server (port 6000) ===
java -cp "target\classes" vn.edu.ltm.network.udp.UdpPongServer 6000
pause
