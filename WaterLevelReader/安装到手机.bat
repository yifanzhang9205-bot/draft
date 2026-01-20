@echo off
echo ========================================
echo 安装APP到手机
echo ========================================
echo.

REM 检查APK文件是否存在
if not exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo [错误] APK文件不存在！
    echo 请先运行: .\gradlew.bat assembleDebug
    pause
    exit /b 1
)

echo [1/2] 查找ADB工具...
set ADB_PATH=

REM 尝试从local.properties读取SDK路径
if exist "local.properties" (
    for /f "tokens=2 delims==" %%i in ('findstr "sdk.dir" local.properties') do (
        set SDK_DIR=%%i
    )
)

REM 移除路径中的反斜杠转义
set SDK_DIR=%SDK_DIR:\=\%

REM 构建ADB路径
if defined SDK_DIR (
    set ADB_PATH=%SDK_DIR%\platform-tools\adb.exe
)

REM 检查ADB是否存在
if not exist "%ADB_PATH%" (
    echo [错误] 找不到ADB工具！
    echo SDK路径: %SDK_DIR%
    echo ADB路径: %ADB_PATH%
    echo.
    echo 请确保:
    echo 1. Android SDK已正确安装
    echo 2. local.properties中的sdk.dir路径正确
    pause
    exit /b 1
)

echo [找到] %ADB_PATH%
echo.

echo [2/2] 安装APK到手机...
echo 请确保:
echo - 手机已通过USB连接到电脑
echo - 手机已开启USB调试
echo - 手机已授权此电脑进行调试
echo.

"%ADB_PATH%" install -r "app\build\outputs\apk\debug\app-debug.apk"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo ✅ 安装成功！
    echo ========================================
    echo.
    echo 现在可以在手机上打开APP进行测试
) else (
    echo.
    echo ========================================
    echo ❌ 安装失败！
    echo ========================================
    echo.
    echo 可能的原因:
    echo 1. 手机未连接或未授权
    echo 2. USB调试未开启
    echo 3. 手机上已有旧版本且签名不同
    echo.
    echo 解决方法:
    echo 1. 检查手机连接: %ADB_PATH% devices
    echo 2. 卸载旧版本后重试
)

echo.
pause
