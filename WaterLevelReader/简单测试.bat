@echo off
echo 🚀 开始API连接测试...
echo.
echo API密钥: sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv
echo API端点: https://api.bitcy.ai/v1/chat/completions
echo 渠道分组: origin
echo.
echo 🔍 测试1: 基本连接...
echo.

powershell -Command "try { $headers = @{'Authorization' = 'Bearer sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv'; 'Content-Type' = 'application/json'; 'Channel' = 'origin'}; $body = '{\"model\": \"gpt-3.5-turbo\", \"messages\": [{\"role\": \"user\", \"content\": \"你好，这是API测试\"}], \"max_tokens\": 50}'; $response = Invoke-RestMethod -Uri 'https://api.bitcy.ai/v1/chat/completions' -Method POST -Headers $headers -Body $body; Write-Host '✅ 连接成功!' -ForegroundColor Green; Write-Host '   AI回复:' $response.choices[0].message.content -ForegroundColor White } catch { Write-Host '❌ 连接失败:' $_.Exception.Message -ForegroundColor Red }"

echo.
echo.
echo 🔍 测试2: 使用curl...
echo.

curl -s -X POST "https://api.bitcy.ai/v1/chat/completions" -H "Authorization: Bearer sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv" -H "Content-Type: application/json" -H "Channel: origin" -d "{\"model\": \"gpt-3.5-turbo\", \"messages\": [{\"role\": \"user\", \"content\": \"测试消息\"}], \"max_tokens\": 30}"

echo.
echo.
echo ✅ 测试完成！
echo 💡 如果看到JSON响应，说明API工作正常
echo 💡 如果看到错误信息，请检查网络连接或API密钥
echo.
echo 📊 现在请检查您的bitcy.ai控制台，应该能看到API调用记录
pause