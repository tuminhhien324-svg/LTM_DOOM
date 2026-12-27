@echo off
chcp 65001 >nul
cd /d "%~dp0..\target\classes"
echo === Bai 6: Khoi dong rmiregistry o port 1099 ===
rmiregistry 1099
pause
