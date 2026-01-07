@echo off
echo ========================================
echo 测试作品模块API
echo ========================================
echo.

set API_BASE=http://localhost:8080/api

echo 1. 登录获取Token...
curl -X POST "%API_BASE%/auth/send-sms" -H "Content-Type: application/json" -d "{\"phone\":\"13800138000\",\"type\":\"login\"}"
echo.
echo.
timeout /t 2 >nul

curl -X POST "%API_BASE%/auth/login" -H "Content-Type: application/json" -d "{\"phone\":\"13800138000\",\"code\":\"123456\"}" > login_response_work.txt
echo.
echo.
type login_response_work.txt
echo.
echo.

echo ========================================
echo 提取Token...
for /f "tokens=2 delims=:," %%a in ('findstr "\"token\"" login_response_work.txt') do (
  set TOKEN=%%a
  set TOKEN=!TOKEN: =!
  set TOKEN=!TOKEN:"=!
)
echo Token: !TOKEN!
echo ========================================
echo.

echo 2. 创建作品(发布)...
curl -X POST "%API_BASE%/works" -H "Content-Type: application/json" -H "Authorization: Bearer !TOKEN!" -d "{\"title\":\"测试作品标题\",\"content\":\"这是测试作品的内容\n第二行内容\",\"cipai\":\"水调歌头\",\"status\":\"published\"}"
echo.
echo.

echo 3. 创建作品(草稿)...
curl -X POST "%API_BASE%/works" -H "Content-Type: application/json" -H "Authorization: Bearer !TOKEN!" -d "{\"title\":\"草稿作品\",\"content\":\"这是草稿内容\",\"status\":\"draft\"}"
echo.
echo.

echo 4. 获取我的作品列表(全部)...
curl -X GET "%API_BASE%/works?status=all&page=1&pageSize=10" -H "Authorization: Bearer !TOKEN!"
echo.
echo.

echo 5. 获取我的作品列表(已发布)...
curl -X GET "%API_BASE%/works?status=published&page=1&pageSize=10" -H "Authorization: Bearer !TOKEN!"
echo.
echo.

echo 6. 获取我的作品列表(草稿)...
curl -X GET "%API_BASE%/works?status=draft&page=1&pageSize=10" -H "Authorization: Bearer !TOKEN!"
echo.
echo.

echo 7. 获取公开作品列表...
curl -X GET "%API_BASE%/works/public?page=1&pageSize=10"
echo.
echo.

echo ========================================
echo 测试完成！请检查返回结果。
echo ========================================
pause
