@echo off
echo ========================================
echo 检查编译环境
echo ========================================

cd /d "%~dp0"

echo 1. 检查Java环境...
java -version
if %errorlevel% neq 0 (
    echo ❌ Java未安装或未配置PATH
    echo 请安装Java JDK 8或更高版本
    pause
    exit /b 1
)

echo.
echo 2. 检查Gradle Wrapper...
if exist "gradlew.bat" (
    echo ✅ Gradle Wrapper存在
) else (
    echo ❌ Gradle Wrapper不存在
    pause
    exit /b 1
)

echo.
echo 3. 尝试编译项目...
gradlew.bat assembleDebug

if %errorlevel% equ 0 (
    echo.
    echo ✅ 编译成功！
    if exist "app\build\outputs\apk\debug\app-debug.apk" (
        echo ✅ APK文件已生成
        echo 文件位置: app\build\outputs\apk\debug\app-debug.apk
    )
) else (
    echo.
    echo ❌ 编译失败
)

echo.
echo 检查完成！
pause