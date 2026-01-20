@echo off
echo ========================================
echo 水尺读数识别应用 - 环境检查工具
echo ========================================
echo.

echo 1. 检查ADB连接...
adb devices
if %errorlevel% neq 0 (
    echo [错误] ADB未找到，请确保Android SDK已正确安装
    pause
    exit /b 1
)
echo.

echo 2. 检查连接的设备...
for /f "tokens=1" %%i in ('adb devices ^| findstr /v "List"') do (
    if not "%%i"=="" (
        echo [成功] 找到设备: %%i
        goto device_found
    )
)
echo [警告] 未找到连接的设备，请检查：
echo   - USB线是否连接
echo   - 手机是否开启USB调试
echo   - 是否授权了USB调试
goto continue

:device_found
echo.

:continue
echo 3. 检查Java环境...
java -version
if %errorlevel% neq 0 (
    echo [错误] Java未找到，Android Studio需要Java环境
) else (
    echo [成功] Java环境正常
)
echo.

echo 4. 检查项目文件...
if exist "app\build.gradle" (
    echo [成功] 找到Android项目文件
) else (
    echo [错误] 未找到项目文件，请确保在正确的目录中运行
)
echo.

echo 5. 检查Gradle Wrapper...
if exist "gradlew.bat" (
    echo [成功] 找到Gradle Wrapper
) else (
    echo [警告] 未找到Gradle Wrapper，可能需要重新创建
)
echo.

echo ========================================
echo 环境检查完成！
echo.
echo 如果所有检查都通过，可以在Android Studio中打开项目
echo 如果有错误，请根据提示解决后重新检查
echo ========================================
pause