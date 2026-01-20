@echo off
echo 🚀 快速API诊断工具 - 更新版
echo.
echo 你的API密钥: sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv
echo.

echo 🔍 测试1: bitcy.ai的实际端点 /v1/responses
curl -v -X POST "https://api.bitcy.ai/v1/responses" ^
  -H "Authorization: Bearer sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv" ^
  -H "Content-Type: application/json" ^
  -H "Channel: origin" ^
  -d "{\"model\": \"gpt-3.5-turbo\", \"messages\": [{\"role\": \"user\", \"content\": \"hi\"}], \"max_tokens\": 5}"

echo.
echo.
echo 🔍 测试2: 标准端点但可能会重定向
curl -v -X POST "https://api.bitcy.ai/v1/chat/completions" ^
  -H "Authorization: Bearer sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv" ^
  -H "Content-Type: application/json" ^
  -H "Channel: origin" ^
  -d "{\"model\": \"gpt-3.5-turbo\", \"messages\": [{\"role\": \"user\", \"content\": \"hi\"}], \"max_tokens\": 5}"

echo.
echo.
echo 🔍 测试3: 无子域名版本
curl -v -X POST "https://bitcy.ai/v1/responses" ^
  -H "Authorization: Bearer sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv" ^
  -H "Content-Type: application/json" ^
  -H "Channel: origin" ^
  -d "{\"model\": \"gpt-3.5-turbo\", \"messages\": [{\"role\": \"user\", \"content\": \"hi\"}], \"max_tokens\": 5}"

echo.
echo.
echo 📊 诊断完成！
echo 💡 重点关注 /v1/responses 端点的结果
echo 💡 如果看到HTTP 200和JSON响应，说明找到了正确端点
pause