@echo off
echo 🧹 清理Gradle缓存...
echo.

echo 正在清理全局Gradle缓存...
rmdir /s /q "%USERPROFILE%\.gradle\caches" 2>nul
rmdir /s /q "%USERPROFILE%\.gradle\daemon" 2>nul
echo ✅ 全局缓存已清理

echo.
echo 正在清理项目缓存...
rmdir /s /q ".gradle" 2>nul
rmdir /s /q "build" 2>nul
rmdir /s /q "app\build" 2>nul
echo ✅ 项目缓存已清理

echo.
echo 🎯 清理完成！
echo 💡 现在请：
echo    1. 关闭Android Studio
echo    2. 重新打开Android Studio
echo    3. 重新打开项目
echo.
pause