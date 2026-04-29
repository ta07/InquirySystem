@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

echo ==========================================
echo  云山科技 · 询价系统 · 一键打包脚本
echo ==========================================
echo.

:: 配置路径（根据实际环境修改）
set "MAVEN_HOME=C:\tools\maven"
set "NODE_HOME=C:\Program Files\nodejs"
set "PROJECT_ROOT=%~dp0"
set "API_DIR=%PROJECT_ROOT%inquiry-system-api"
set "WEB_DIR=%PROJECT_ROOT%inquiry-system-web"

:: 检查必要工具
echo [1/4] 检查环境依赖...
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo [错误] Maven 未找到: %MAVEN_HOME%
    echo 请修改本脚本中的 MAVEN_HOME 路径，或将 Maven bin 目录加入系统 PATH
    pause
    exit /b 1
)

echo [OK] 环境检查通过
echo.

:: 设置 PATH
set "PATH=%MAVEN_HOME%\bin;%NODE_HOME%;%PATH%"

:: 后端编译
echo [2/4] 后端编译打包...
cd /d "%API_DIR%"
call mvn clean package -DskipTests -q
if %errorlevel% neq 0 (
    echo [错误] 后端编译失败，请检查上述日志
    pause
    exit /b 1
)
echo [OK] 后端打包成功: target\inquiry-system-api-1.0.0.jar
echo.

:: 前端构建
echo [3/4] 前端构建打包...
cd /d "%WEB_DIR%"
call npm run build
if %errorlevel% neq 0 (
    echo [错误] 前端构建失败，请检查上述日志
    pause
    exit /b 1
)
echo [OK] 前端构建成功: dist\
echo.

:: Docker 镜像构建（仅构建，不自动部署）
echo [4/4] Docker 镜像构建...
cd /d "%PROJECT_ROOT%"
docker compose build --no-cache app
if %errorlevel% neq 0 (
    echo [警告] Docker 镜像构建失败，请检查 Docker 是否已启动
    pause
    exit /b 1
)
echo [OK] Docker 镜像构建成功
echo.

echo ==========================================
echo  打包完成！
echo ==========================================
echo.
echo 构建产物:
echo   后端 JAR : inquiry-system-api\target\inquiry-system-api-1.0.0.jar
echo   前端 DIST: inquiry-system-web\dist\
echo   Docker 镜像: inquirysystem-app:latest
echo.
echo 如需部署到本地 Docker，请手动执行以下命令:
echo   docker compose up -d app
echo.
echo 访问地址:
echo   前端页面: http://localhost/
echo   后端API : http://localhost:8003/api/doc.html
echo   管理账号: admin / admin123
echo.
pause
