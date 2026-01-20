@echo off
echo ========================================
echo 简单编译测试
echo ========================================

cd /d "%~dp0"

echo 1. 清理项目...
call gradlew clean

echo.
echo 2. 编译项目...
call gradlew assembleDebug

echo.
echo 3. 检查APK是否生成...
if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo ✅ APK编译成功！
    echo 文件位置: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo ❌ APK编译失败
)

echo.
echo 测试完成！
pause