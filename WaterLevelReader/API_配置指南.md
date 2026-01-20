# 🔑 API配置指南 - 开始测试功能

## 📋 **需要的API信息**

### **选择一个AI服务提供商：**

#### 1. **OpenAI GPT-4V (推荐)**
- **API密钥**: `sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`
- **模型名称**: `gpt-4-vision-preview`
- **费用**: ~$0.01-0.03/图片
- **优势**: 最强视觉理解能力，最佳识别准确率

#### 2. **Claude 3 Vision**
- **API密钥**: `sk-ant-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`
- **模型名称**: `claude-3-sonnet-20240229`
- **费用**: ~$0.003-0.015/图片
- **优势**: 高准确率和安全性，详细推理过程

#### 3. **Google Gemini Pro Vision**
- **API密钥**: `AIzaSyxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`
- **模型名称**: `gemini-pro-vision`
- **费用**: ~$0.0025-0.01/图片
- **优势**: 成本最低，响应速度快

## 🔧 **配置步骤**

### **第1步：创建配置文件**
在项目中创建 `local.properties` 文件（如果还没有的话）：

```properties
# API配置
AI_API_KEY=你的API密钥
AI_SERVICE_TYPE=openai
# 可选值: openai, claude, gemini

# OpenAI配置
OPENAI_BASE_URL=https://api.openai.com/v1
OPENAI_MODEL=gpt-4-vision-preview

# Claude配置  
CLAUDE_BASE_URL=https://api.anthropic.com/v1
CLAUDE_MODEL=claude-3-sonnet-20240229

# Gemini配置
GEMINI_BASE_URL=https://generativelanguage.googleapis.com/v1
GEMINI_MODEL=gemini-pro-vision
```

### **第2步：更新AIEnhancedDetector.kt**
我需要更新代码来读取这些配置：

```kotlin
class AIEnhancedDetector(
    private val context: Context,
    private val apiKey: String = getApiKey(),
    private val serviceType: String = getServiceType()
) {
    
    companion object {
        private fun getApiKey(): String {
            return BuildConfig.AI_API_KEY ?: "demo_key"
        }
        
        private fun getServiceType(): String {
            return BuildConfig.AI_SERVICE_TYPE ?: "openai"
        }
    }
    
    // ... 其他代码
}
```

### **第3步：测试连接**
创建一个简单的测试方法：

```kotlin
suspend fun testApiConnection(): Boolean {
    return try {
        val testRequest = when (serviceType) {
            "openai" -> createOpenAITestRequest()
            "claude" -> createClaudeTestRequest()
            "gemini" -> createGeminiTestRequest()
            else -> throw IllegalArgumentException("不支持的服务类型: $serviceType")
        }
        
        val response = httpClient.post(testRequest)
        response.status.isSuccess()
    } catch (e: Exception) {
        Log.e("APITest", "API连接测试失败", e)
        false
    }
}
```

## 🚀 **快速开始测试**

### **方法1：使用您的API密钥**
如果您有API密钥，请告诉我：
1. 您选择哪个AI服务？(OpenAI/Claude/Gemini)
2. 您的API密钥是什么？
3. 是否有特殊的API端点URL？

### **方法2：使用演示模式**
如果暂时没有API密钥，我可以创建一个演示模式：

```kotlin
class DemoModeDetector : WaterLevelDetector {
    override suspend fun analyzeVideo(videoUri: Uri): AnalysisResult {
        // 模拟分析过程
        delay(2000) // 模拟处理时间
        
        return AnalysisResult(
            reading = 125.5f + (Random.nextFloat() * 4 - 2), // 模拟读数
            confidence = 0.95f + (Random.nextFloat() * 0.04f), // 模拟置信度
            processingTime = 2000L,
            analysisMethod = "演示模式"
        )
    }
}
```

## 📱 **测试流程**

### **完整测试步骤：**

1. **配置API** → 添加您的API密钥
2. **编译应用** → `./gradlew assembleDebug`
3. **安装到手机** → `adb install app-debug.apk`
4. **录制测试视频** → 拍摄水尺视频
5. **运行分析** → 测试商业化分析功能
6. **查看结果** → 验证分层结果展示

### **测试重点：**

- ✅ **环境识别** - 是否正确识别海况类型
- ✅ **定价计算** - 费用是否合理计算
- ✅ **结果展示** - 不同用户等级的信息展示
- ✅ **错误处理** - API失败时的降级机制

## 🔍 **调试信息**

测试时请关注这些日志：
```
CommercialEngine: 开始商业化智能分析
MaritimeEnvironmentClassifier: 环境分级: 一般海况
SmartPricingEngine: 定价计算: $2.99
AIEnhancedDetector: API调用成功，置信度: 96.5%
```

## ❓ **常见问题**

**Q: API调用失败怎么办？**
A: 系统会自动降级到本地OpenCV分析，确保功能可用

**Q: 如何切换不同的AI服务？**
A: 修改 `local.properties` 中的 `AI_SERVICE_TYPE` 参数

**Q: 测试需要什么样的视频？**
A: 建议准备不同质量的水尺视频：清晰的、模糊的、有反光的、角度倾斜的

---

**请告诉我您的API配置信息，我立即帮您完成最后的配置步骤！** 🚀