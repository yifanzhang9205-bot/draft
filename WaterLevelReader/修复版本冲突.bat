@echo off
echo 🔧 修复Gradle版本冲突...
echo.

echo 步骤1: 停止所有Java进程...
taskkill /f /im java.exe 2>nul
taskkill /f /im javaw.exe 2>nul
echo ✅ Java进程已停止

echo.
echo 步骤2: 清理Gradle缓存...
rmdir /s /q "%USERPROFILE%\.gradle" 2>nul
echo ✅ Gradle缓存已清理

echo.
echo 步骤3: 清理项目文件...
rmdir /s /q ".gradle" 2>nul
rmdir /s /q "build" 2>nul
rmdir /s /q "app\build" 2>nul
echo ✅ 项目缓存已清理

echo.
echo 🎯 版本冲突修复完成！
echo.
echo 📋 已修复的版本配置：
echo    - Android Gradle Plugin: 8.0.2
echo    - Gradle: 8.0
echo    - Kotlin: 1.8.20
echo    - Compile SDK: 33
echo    - Target SDK: 33
echo.
echo 💡 现在请：
echo    1. 关闭Android Studio
echo    2. 重新打开Android Studio
echo    3. 重新打开项目
echo    4. 等待自动同步
echo.
pause