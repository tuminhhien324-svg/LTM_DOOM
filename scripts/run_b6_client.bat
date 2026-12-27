@echo off
chcp 65001 >nul
cd /d "%~dp0.."
echo === Bai 6: Goi ham tu xa qua RMI Client ===
java -cp "target\classes" vn.edu.ltm.network.rmi.client.RmiClientMain 127.0.0.1 1099 LabService "Lap Trinh Mang RMI"
pause
