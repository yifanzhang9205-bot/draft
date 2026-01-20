@echo off
chcp 65001 >nul
echo ========================================
echo 一键编译 Android APK
echo ========================================
echo.

cd /d "%~dp0"

echo [1/4] 检查Java环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java未找到！
    echo.
    echo 请按以下步骤操作：
    echo 1. 关闭此窗口
    echo 2. 重启电脑
    echo 3. 重启后再次运行此文件
    echo.
    echo 如果重启后还是不行，请检查Java是否正确安装
    pause
    exit /b 1
)
echo ✅ Java环境正常
echo.

echo [2/4] 清理旧的编译文件...
call gradlew.bat clean >nul 2>&1
echo ✅ 清理完成
echo.

echo [3/4] 开始编译项目...
echo （首次编译需要下载依赖，可能需要5-10分钟）
echo.
call gradlew.bat assembleDebug

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo ✅ 编译成功！
    echo ========================================
    echo.
    echo APK文件位置：
    echo app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo [4/4] 打开APK所在文件夹...
    if exist "app\build\outputs\apk\debug\app-debug.apk" (
        explorer "app\build\outputs\apk\debug"
    )
) else (
    echo.
    echo ========================================
    echo ❌ 编译失败
    echo ========================================
    echo.
    echo 请检查上面的错误信息
)

echo.
pause