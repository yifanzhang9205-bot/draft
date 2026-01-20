@echo off
echo 🔥 终极Gradle修复工具
echo.
echo ⚠️  这将完全清理所有Gradle缓存和进程
echo ⚠️  请确保已保存所有工作
echo.
pause

echo.
echo 步骤1: 强制停止所有Java和Gradle进程...
taskkill /f /im java.exe 2>nul
taskkill /f /im javaw.exe 2>nul
taskkill /f /im gradle.exe 2>nul
taskkill /f /im gradlew.exe 2>nul
echo ✅ 所有进程已停止

echo.
echo 步骤2: 删除全局Gradle缓存...
rmdir /s /q "%USERPROFILE%\.gradle" 2>nul
echo ✅ 全局Gradle缓存已删除

echo.
echo 步骤3: 删除项目缓存...
rmdir /s /q ".gradle" 2>nul
rmdir /s /q "build" 2>nul
rmdir /s /q "app\build" 2>nul
echo ✅ 项目缓存已删除

echo.
echo 步骤4: 删除Android Studio缓存...
rmdir /s /q "%USERPROFILE%\.android\build-cache" 2>nul
rmdir /s /q "%USERPROFILE%\AppData\Local\Android\Sdk\.temp" 2>nul
echo ✅ Android Studio缓存已删除

echo.
echo 步骤5: 清理系统临时文件...
del /q /s "%TEMP%\*gradle*" 2>nul
del /q /s "%TEMP%\*android*" 2>nul
echo ✅ 系统临时文件已清理

echo.
echo 🎯 终极清理完成！
echo.
echo 📋 现在请按顺序操作：
echo    1. 完全关闭Android Studio
echo    2. 等待10秒
echo    3. 重新启动电脑（推荐）
echo    4. 重新打开Android Studio
echo    5. 重新打开项目
echo.
echo 💡 如果重启电脑不方便，至少要：
echo    - 关闭Android Studio
echo    - 等待30秒
echo    - 重新打开Android Studio
echo.
pause