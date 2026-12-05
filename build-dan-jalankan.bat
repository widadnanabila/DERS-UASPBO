@echo off
REM Compile dan jalankan DERS (butuh JDK 11+ dan driver MariaDB di folder lib\)
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 exit /b 1
java -cp "out;lib\*" ders.Main
