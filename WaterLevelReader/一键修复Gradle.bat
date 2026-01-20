@echo off
echo 🔧 一键修复Gradle问题...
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
echo 🎯 修复完成！
echo.
echo 📋 现在请按顺序操作：
echo    1. 关闭Android Studio
echo    2. 等待5秒
echo    3. 重新打开Android Studio
echo    4. 重新打开项目
echo    5. 等待自动同步
echo.
echo 💡 如果还有问题，可能是网络问题，建议使用手机热点
echo.
pause