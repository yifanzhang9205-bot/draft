@echo off
chcp 65001 >nul
echo.
echo ========================================
echo 🧹 清理Android Studio残留文件
echo ========================================
echo.

echo 正在清理用户配置文件...
echo.

if exist "%USERPROFILE%\.android" (
    echo 删除 .android 文件夹...
    rmdir /s /q "%USERPROFILE%\.android"
    echo ✅ .android 已删除
) else (
    echo ℹ️  .android 文件夹不存在
)

if exist "%USERPROFILE%\.gradle" (
    echo 删除 .gradle 文件夹...
    rmdir /s /q "%USERPROFILE%\.gradle"
    echo ✅ .gradle 已删除
) else (
    echo ℹ️  .gradle 文件夹不存在
)

if exist "%USERPROFILE%\AppData\Local\Android" (
    echo 删除 AppData\Local\Android 文件夹...
    rmdir /s /q "%USERPROFILE%\AppData\Local\Android"
    echo ✅ AppData\Local\Android 已删除
) else (
    echo ℹ️  AppData\Local\Android 文件夹不存在
)

echo.
echo 清理Android Studio配置文件夹...
for /d %%i in ("%USERPROFILE%\AppData\Roaming\Google\AndroidStudio*") do (
    if exist "%%i" (
        echo 删除 %%i...
        rmdir /s /q "%%i"
        echo ✅ %%i 已删除
    )
)

echo.
echo 停止可能的Java进程...
taskkill /f /im java.exe 2>nul
taskkill /f /im gradle.exe 2>nul
echo ✅ Java进程已停止

echo.
echo ========================================
echo 🎉 清理完成！
echo ========================================
echo.
echo 现在可以安全地安装新版本Android Studio了
echo.
echo 📥 下载地址：https://developer.android.com/studio
echo 💡 建议选择标准安装，并使用嵌入式JDK
echo.
pause