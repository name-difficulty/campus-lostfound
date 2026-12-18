@echo off
chcp 65001 >nul
title 校园失物招领 - 后端服务
echo ============================================
echo   校园失物招领与认领审核管理系统 - 后端
echo ============================================
echo.

set JAVA_HOME=C:\Users\Administrator\.jdks\ms-17.0.15
cd /d "%~dp0backend"

echo 正在启动后端服务（端口 8080）...
echo 数据库：localhost:3306/campus_lostfound
echo 配置文件：application-local.yml（本地密码，不上传Git）
echo.

"%JAVA_HOME%\bin\java.exe" -jar target\lostfound-backend-1.0.0.jar --spring.profiles.active=local

pause
