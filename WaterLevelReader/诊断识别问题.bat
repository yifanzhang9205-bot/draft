@echo off
echo ========================================
echo 诊断水尺识别问题
echo ========================================
echo.

REM 查找ADB
set ADB_PATH=
if exist "local.properties" (
    for /f "tokens=2 delims==" %%i in ('findstr "sdk.dir" local.properties') do (
        set SDK_DIR=%%i
    )
)
set SDK_DIR=%SDK_DIR:\=\%
if defined SDK_DIR (
    set ADB_PATH=%SDK_DIR%\platform-tools\adb.exe
)

if not exist "%ADB_PATH%" (
    echo [错误] 找不到ADB工具
    pause
    exit /b 1
)

echo [1] 清除旧日志
"%ADB_PATH%" logcat -c

echo.
echo [2] 开始监控日志
echo 请在手机上:
echo 1. 打开APP
echo 2. 上传视频
echo 3. 等待分析完成
echo.
echo 按 Ctrl+C 停止监控
echo.
echo ========================================
echo 日志输出:
echo ========================================

REM 过滤关键日志
"%ADB_PATH%" logcat -s VideoAnalysisActivity:* RealApiDetector:* System.err:*

pause
