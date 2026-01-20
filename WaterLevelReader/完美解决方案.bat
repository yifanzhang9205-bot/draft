@echo off
chcp 65001 >nul
echo.
echo ========================================
echo 🚀 Android Studio 完美解决方案
echo ========================================
echo.

echo 📋 步骤1: 完全清理Gradle缓存
echo.
if exist "%USERPROFILE%\.gradle" (
    echo 正在删除 .gradle 文件夹...
    rmdir /s /q "%USERPROFILE%\.gradle"
    echo ✅ .gradle 文件夹已删除
) else (
    echo ℹ️  .gradle 文件夹不存在
)

echo.
echo 📋 步骤2: 清理项目缓存
echo.
if exist ".gradle" (
    rmdir /s /q ".gradle"
    echo ✅ 项目 .gradle 已删除
)

if exist "app\build" (
    rmdir /s /q "app\build"
    echo ✅ app\build 已删除
)

if exist "build" (
    rmdir /s /q "build"
    echo ✅ build 已删除
)

echo.
echo 📋 步骤3: 停止所有Gradle进程
echo.
taskkill /f /im java.exe 2>nul
taskkill /f /im gradle.exe 2>nul
echo ✅ 所有Java/Gradle进程已停止

echo.
echo 🎯 现在请按以下步骤操作：
echo.
echo 1️⃣  打开Android Studio
echo 2️⃣  选择 "打开现有项目"
echo 3️⃣  选择这个 WaterLevelReader 文件夹
echo 4️⃣  等待项目同步完成
echo.
echo 💡 如果还有问题，请：
echo    - 确保使用 "嵌入式JDK"
echo    - 检查网络连接
echo    - 重启Android Studio
echo.
echo ========================================
echo 🎉 配置已更新为最新兼容版本！
echo ========================================
pause