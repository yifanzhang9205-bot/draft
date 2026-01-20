@echo off
echo 🔧 修复Gradle下载问题...
echo.

echo 步骤1: 清理损坏的Gradle文件...
rmdir /s /q "%USERPROFILE%\.gradle\wrapper\dists\gradle-8.2-bin" 2>nul
echo ✅ 清理完成

echo.
echo 步骤2: 清理项目Gradle缓存...
rmdir /s /q ".gradle" 2>nul
echo ✅ 项目缓存清理完成

echo.
echo 步骤3: 重新同步项目...
echo 💡 现在请在Android Studio中执行以下操作：
echo    1. File -> Invalidate Caches and Restart
echo    2. 选择 "Invalidate and Restart"
echo    3. 等待重新启动后自动同步

echo.
echo 🌐 如果仍然失败，可能是网络问题，建议：
echo    - 使用VPN或手机热点
echo    - 或者手动下载Gradle（见下面的说明）

pause