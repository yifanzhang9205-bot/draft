@echo off
echo 🔥 重新创建Android项目
echo.
echo 这将删除所有Gradle相关文件，重新开始
echo.
pause

echo 步骤1: 删除所有Gradle文件...
rmdir /s /q ".gradle" 2>nul
rmdir /s /q "build" 2>nul
rmdir /s /q "app\build" 2>nul
rmdir /s /q "gradle" 2>nul
del "gradlew" 2>nul
del "gradlew.bat" 2>nul
del "gradle.properties" 2>nul
echo ✅ Gradle文件已删除

echo.
echo 步骤2: 清理全局缓存...
rmdir /s /q "%USERPROFILE%\.gradle" 2>nul
echo ✅ 全局缓存已清理

echo.
echo 🎯 清理完成！
echo 💡 现在请在Android Studio中：
echo    1. 关闭当前项目
echo    2. 选择 "New Project" 或"新建项目"
echo    3. 选择 "Empty Activity"
echo    4. 项目名称: WaterLevelReader
echo    5. 包名: com.waterlevel.reader
echo    6. 语言: Kotlin
echo    7. 最小SDK: API 24
echo.
pause