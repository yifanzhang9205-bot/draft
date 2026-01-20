#!/usr/bin/env powershell
# API连接测试脚本 - PowerShell版本

Write-Host "🚀 开始API连接测试..." -ForegroundColor Green
Write-Host "API端点: https://api.bitcy.ai/v1/chat/completions" -ForegroundColor Cyan
Write-Host "渠道分组: origin" -ForegroundColor Cyan
Write-Host "API密钥: sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv" -ForegroundColor Cyan
Write-Host "=" * 50

# 测试1: 基本连接
Write-Host "`n🔍 测试1: 基本连接..." -ForegroundColor Yellow

$headers = @{
    "Authorization" = "Bearer sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv"
    "Content-Type" = "application/json"
    "Channel" = "origin"
}

$body = @{
    model = "gpt-3.5-turbo"
    messages = @(
        @{
            role = "user"
            content = "你好，这是一个API连接测试"
        }
    )
    max_tokens = 50
} | ConvertTo-Json -Depth 3

try {
    $startTime = Get-Date
    $response = Invoke-RestMethod -Uri "https://api.bitcy.ai/v1/chat/completions" -Method POST -Headers $headers -Body $body -TimeoutSec 30
    $endTime = Get-Date
    $responseTime = ($endTime - $startTime).TotalMilliseconds
    
    Write-Host "✅ 基本连接成功!" -ForegroundColor Green
    Write-Host "   响应时间: $([math]::Round($responseTime))ms" -ForegroundColor White
    Write-Host "   AI回复: $($response.choices[0].message.content)" -ForegroundColor White
    
    # 测试2: 视觉识别
    Write-Host "`n🔍 测试2: 视觉识别..." -ForegroundColor Yellow
    
    $visionBody = @{
        model = "gpt-4-vision-preview"
        messages = @(
            @{
                role = "user"
                content = @(
                    @{
                        type = "text"
                        text = "这是什么颜色的图片？请简短回答。"
                    },
                    @{
                        type = "image_url"
                        image_url = @{
                            url = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8/5+hHgAHggJ/PchI7wAAAABJRU5ErkJggg=="
                        }
                    }
                )
            }
        )
        max_tokens = 100
    } | ConvertTo-Json -Depth 5
    
    $startTime = Get-Date
    $visionResponse = Invoke-RestMethod -Uri "https://api.bitcy.ai/v1/chat/completions" -Method POST -Headers $headers -Body $visionBody -TimeoutSec 60
    $endTime = Get-Date
    $visionResponseTime = ($endTime - $startTime).TotalMilliseconds
    
    Write-Host "✅ 视觉识别成功!" -ForegroundColor Green
    Write-Host "   响应时间: $([math]::Round($visionResponseTime))ms" -ForegroundColor White
    Write-Host "   GPT-4V回复: $($visionResponse.choices[0].message.content)" -ForegroundColor White
    
    Write-Host "`n" + "=" * 50
    Write-Host "🎉 所有测试通过！您的API已完全可用！" -ForegroundColor Green
    Write-Host "💡 现在可以在Android应用中使用真实的AI水尺识别功能了！" -ForegroundColor Cyan
    
} catch {
    Write-Host "❌ 连接失败: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "   详细错误: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "   服务器响应: $responseBody" -ForegroundColor Red
    }
}

Write-Host "`n按任意键退出..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")