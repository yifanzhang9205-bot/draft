@echo off
chcp 65001 >nul
echo.
echo ========================================
echo 🚀 创建最简单的水尺识别应用
echo ========================================
echo.

echo 正在删除复杂的文件...

REM 删除所有复杂的文件
del "app\src\main\java\com\waterlevel\reader\AIEnhancedDetector.kt" 2>nul
del "app\src\main\java\com\waterlevel\reader\ImageOptimizer.kt" 2>nul
del "app\src\main\java\com\waterlevel\reader\SmartUserInterface.kt" 2>nul
del "app\src\main\java\com\waterlevel\reader\AdaptiveAnalysisEngine.kt" 2>nul
del "app\src\main\java\com\waterlevel\reader\VideoQualityAssessor.kt" 2>nul
del "app\src\main\java\com\waterlevel\reader\RealApiDetector.kt" 2>nul
del "app\src\main\java\com\waterlevel\reader\RealApiResultActivity.kt" 2>nul
del "app\src\main\java\com\waterlevel\reader\ApiConfigManager.kt" 2>nul

echo ✅ 复杂文件已删除
echo.
echo 现在项目只包含最基本的功能：
echo - MainActivity.kt (主页面)
echo - VideoAnalysisActivity.kt (视频分析)
echo - WaterLevelDetector.kt (核心算法)
echo - ApiTestActivity.kt (API测试)
echo - CommercialEngine.kt (商业引擎)
echo - CommercialResultActivity.kt (结果页面)
echo - ApiConnectionTester.kt (连接测试)
echo.
pause