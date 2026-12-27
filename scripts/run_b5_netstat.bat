@echo off
chcp 65001 >nul
echo === Bai 5: Kiem tra port UDP 6000 bang netstat ===
netstat -ano -p udp | findstr :6000
pause
