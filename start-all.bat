@echo off
echo ======================================
echo 诗词赏析平台 - 启动脚本
echo ======================================
echo.

echo [1/3] 检查后端端口 8080...
netstat -ano | findstr :8080 >nul
if %errorlevel% == 0 (
    echo 端口 8080 已被占用，请先关闭已运行的后端服务
    pause
    exit /b 1
)

echo [2/3] 检查前端端口 3000...
netstat -ano | findstr :3000 >nul
if %errorlevel% == 0 (
    echo 端口 3000 已被占用，请先关闭已运行的前端服务
    pause
    exit /b 1
)

echo [3/3] 启动后端和前端服务...
echo.
echo 后端服务将在新窗口启动...
echo 前端服务将在当前窗口启动...
echo.

start "诗词赏析平台-后端" cmd /k "cd /d %~dp0 && mvn spring-boot:run"
timeout /t 5 /nobreak >nul

cd frontend
echo 启动前端开发服务器...
npm run dev

pause
