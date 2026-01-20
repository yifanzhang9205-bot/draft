package com.waterlevel.reader

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

/**
 * 真实API水尺检测器
 * 使用您提供的API密钥进行真实的AI分析
 */
class RealApiDetector(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "RealApiDetector"
        
        // 您的API配置 - 使用正确的Base URL
        private val API_KEY = "sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv"
        private val API_URL = "https://api.bltcy.ai/v1/chat/completions"
        private val MODEL_NAME = "gpt-4o" // 使用gpt-4o模型
        
        // 船舶吃水标尺识别提示词 - 实际标注方式
        private val WATER_LEVEL_PROMPT = """
你是专业的船舶吃水读数专家。我会给你一张船舶吃水标尺（Draft Mark）的照片。

标尺标注方式（从下到上）：
0, 2, 4, 6, 8, 1M, 2, 4, 6, 8, 2M, 2, 4, 6, 8, 3M, 2, 4, 6, 8, 4M...

标注规则：
- 单位是分米（decimeter）
- 只标注偶数：0, 2, 4, 6, 8
- 每米用"M"标记：1M, 2M, 3M, 4M, 10M...
- 每个数字高10厘米
- 数字笔画宽度约2厘米
- **数字底部**代表该数字的吃水值

数字含义：
- "0" = 0.0米
- "2" = 0.2米
- "4" = 0.4米
- "6" = 0.6米
- "8" = 0.8米
- "1M" = 1.0米
- "2"(在1M上面) = 1.2米
- "4"(在1M上面) = 1.4米
- "6"(在1M上面) = 1.6米
- "8"(在1M上面) = 1.8米
- "2M" = 2.0米
- "2"(在10M上面) = 10.2米
- "4"(在10M上面) = 10.4米

读数方法（以"2"在10M上面为例）：
- 水线在"2"的底部 → 10.2米
- 水线在"2"的中间 → 10.25米
- 水线在"2"的顶部 → 10.3米
- 水线在"2"和"4"之间中点 → 10.35米
- 水线在"2"和"4"之间3/4处 → 10.275米

关键提示：
1. 先找到最近的"M"标记（如10M），确定整数米位
2. 再看"M"上面的数字（如2, 4），确定分米位
3. 根据水线在数字上的位置，估算厘米位
4. 数字笔画宽度2cm可作为参考

读数步骤：
1. 找到水线位置（水与船体交界线）
2. 找到水线下方最近的"M"标记（如10M）
3. 找到水线附近的数字（如2或4）
4. 判断水线在该数字的位置（底部/中间/顶部）
5. 计算精确读数

返回格式（纯JSON，不要markdown代码块）：
{
  "reading": 10.275,
  "confidence": 0.95,
  "analysis": "看到10M标记，水线在10M上方的数字2和4之间，水线位于2的顶部偏上约3/4处，读数为10.275米",
  "water_surface_quality": "平静",
  "ruler_visibility": "清晰",
  "wave_condition": "无波浪"
}

说明：
- reading: 吃水深度（米），精确到0.01米
- confidence: 置信度0-1
- analysis: 必须详细说明看到的M标记、数字、水线位置和计算过程
- 如果看不到标尺或水面，reading=-1, confidence=0
- 只返回JSON，不要其他内容
        """.trimIndent()
    }
    
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
    
    /**
     * 分析水尺图片 - 带自我验证
     */
    suspend fun analyzeWaterLevel(bitmap: Bitmap): WaterLevelResult = withContext(Dispatchers.IO) {
        try {
            Log.i(TAG, "开始真实API分析")
            
            // 1. 将图片转换为Base64
            val base64Image = bitmapToBase64(bitmap)
            Log.i(TAG, "图片转换完成，大小: ${base64Image.length} 字符")
            
            // 2. 第一次分析：获取初步读数
            val firstResult = performFirstAnalysis(base64Image)
            Log.i(TAG, "第一次分析: ${firstResult.waterLevel}M, 置信度: ${firstResult.confidence}")
            
            // 3. 如果置信度低于0.7，进行第二次验证分析
            if (firstResult.confidence < 0.7f || firstResult.waterLevel < 0) {
                Log.i(TAG, "置信度较低，进行第二次验证分析")
                val secondResult = performVerificationAnalysis(base64Image, firstResult)
                Log.i(TAG, "第二次分析: ${secondResult.waterLevel}M, 置信度: ${secondResult.confidence}")
                return@withContext secondResult
            }
            
            firstResult
            
        } catch (e: Exception) {
            Log.e(TAG, "API分析失败", e)
            // 返回错误结果
            WaterLevelResult(
                waterLevel = -1f,
                confidence = 0f,
                frameCount = 0,
                analysis = "分析失败: ${e.message}",
                waterSurfaceQuality = "未知",
                rulerVisibility = "未知",
                waveCondition = "未知",
                processingTime = 0L,
                success = false,
                errorMessage = e.message
            )
        }
    }
    
    /**
     * 第一次分析：获取初步读数
     */
    private suspend fun performFirstAnalysis(base64Image: String): WaterLevelResult {
        val requestBody = buildApiRequest(base64Image, isVerification = false)
        val response = sendApiRequest(requestBody)
        return parseApiResponse(response)
    }
    
    /**
     * 第二次验证分析：让AI检查和纠正
     */
    private suspend fun performVerificationAnalysis(
        base64Image: String, 
        firstResult: WaterLevelResult
    ): WaterLevelResult {
        val requestBody = buildVerificationRequest(base64Image, firstResult)
        val response = sendApiRequest(requestBody)
        return parseApiResponse(response)
    }
    
    /**
     * 将Bitmap转换为Base64字符串
     */
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        
        // 压缩图片以减少传输大小
        val quality = when {
            bitmap.width * bitmap.height > 1000000 -> 60 // 大图片低质量
            bitmap.width * bitmap.height > 500000 -> 75  // 中等图片中等质量
            else -> 85 // 小图片高质量
        }
        
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        val imageBytes = outputStream.toByteArray()
        
        Log.i(TAG, "图片压缩完成: 原始=${bitmap.width}x${bitmap.height}, 大小=${imageBytes.size}字节")
        
        return Base64.encodeToString(imageBytes, Base64.NO_WRAP)
    }
    
    /**
     * 构建API请求体
     */
    private fun buildApiRequest(base64Image: String, isVerification: Boolean = false): RequestBody {
        val requestJson = JSONObject().apply {
            put("model", MODEL_NAME)
            put("max_tokens", 1000)
            put("temperature", 0.1) // 低温度确保结果稳定
            
            // 构建消息数组
            val messages = JSONArray().apply {
                // 系统提示词
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", WATER_LEVEL_PROMPT)
                })
                
                // 用户消息（包含图片）
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", JSONArray().apply {
                        // 文本部分 - 实际标注方式说明
                        put(JSONObject().apply {
                            put("type", "text")
                            put("text", """
这是一张船舶吃水标尺（Draft Mark）的照片。

标尺标注方式（从下到上）：
0, 2, 4, 6, 8, 1M, 2, 4, 6, 8, 2M, 2, 4, 6, 8, 3M...

重要规则：
1. 标尺只标注偶数：0, 2, 4, 6, 8
2. 每米用"M"标记：1M, 2M, 3M...10M...
3. 每个数字高10厘米，笔画宽约2厘米
4. **数字底部**代表该数字的吃水值

数字含义示例：
- "2"(在10M上面) = 10.2米
- "4"(在10M上面) = 10.4米
- "6"(在10M上面) = 10.6米
- "8"(在10M上面) = 10.8米

读数方法（以10M上方的"2"为例）：
- 水线在"2"底部 → 10.2米
- 水线在"2"中间 → 10.25米
- 水线在"2"顶部 → 10.3米
- 水线在"2"和"4"之间 → 10.2-10.4米之间

读数步骤：
1. 找到水线位置（水与船体交界线）
2. 找到水线下方最近的"M"标记（如10M）
3. 找到水线附近的数字（如2或4）
4. 判断水线在该数字的位置
5. 计算精确读数

在analysis中必须说明：
- 看到的M标记（如10M）
- 看到的数字（如2, 4）
- 水线在数字上的位置
- 详细的计算过程

请按照系统提示的JSON格式返回结果。
                            """.trimIndent())
                        })
                        
                        // 图片部分
                        put(JSONObject().apply {
                            put("type", "image_url")
                            put("image_url", JSONObject().apply {
                                put("url", "data:image/jpeg;base64,$base64Image")
                                put("detail", "high") // 高细节模式
                            })
                        })
                    })
                })
            }
            
            put("messages", messages)
        }
        
        return RequestBody.create(
            "application/json".toMediaType(),
            requestJson.toString()
        )
    }
    
    /**
     * 构建验证请求 - 让AI检查和纠正自己的答案
     */
    private fun buildVerificationRequest(base64Image: String, firstResult: WaterLevelResult): RequestBody {
        val requestJson = JSONObject().apply {
            put("model", MODEL_NAME)
            put("max_tokens", 1000)
            put("temperature", 0.1)
            
            val messages = JSONArray().apply {
                // 系统提示词
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", """
你是专业的船舶吃水读数专家。现在需要你验证和纠正一个读数。

标尺规则：
- 标注方式：0, 2, 4, 6, 8, 1M, 2, 4, 6, 8, 2M...
- 只标注偶数，每米用M标记
- 数字底部代表该数字的吃水值
- 每个数字高10cm

常见错误：
1. 把"2"(在10M上方)误读为0.2米，正确应该是10.2米
2. 忽略M标记，导致整数位错误
3. 没有正确理解数字底部为基准

验证步骤：
1. 重新仔细观察图片
2. 找到M标记（如10M, 11M）
3. 找到水线附近的数字
4. 检查第一次读数是否合理
5. 如果发现错误，给出正确读数

返回JSON格式（不要markdown）：
{
  "reading": 正确的读数（米）,
  "confidence": 置信度0-1,
  "analysis": "详细说明：看到的M标记、数字、第一次读数的问题、正确读数的理由",
  "water_surface_quality": "平静/波浪",
  "ruler_visibility": "清晰/模糊",
  "wave_condition": "无波浪/小波浪/大波浪"
}
                    """.trimIndent())
                })
                
                // 用户消息
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", JSONArray().apply {
                        put(JSONObject().apply {
                            put("type", "text")
                            put("text", """
第一次分析给出的读数是：${firstResult.waterLevel}米
置信度：${firstResult.confidence}
分析：${firstResult.analysis}

请重新仔细观察这张图片，验证这个读数是否正确。

特别注意：
1. 是否正确识别了M标记？
2. 数字是在哪个M上方？
3. 读数的整数位是否正确？
4. 如果第一次读数明显不合理（如小于1米或大于20米），很可能是理解错误

请给出你验证后的正确读数。
                            """.trimIndent())
                        })
                        
                        put(JSONObject().apply {
                            put("type", "image_url")
                            put("image_url", JSONObject().apply {
                                put("url", "data:image/jpeg;base64,$base64Image")
                                put("detail", "high")
                            })
                        })
                    })
                })
            }
            
            put("messages", messages)
        }
        
        return RequestBody.create(
            "application/json".toMediaType(),
            requestJson.toString()
        )
    }
    
    /**
     * 发送API请求
     */
    private suspend fun sendApiRequest(requestBody: RequestBody): String = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(API_URL)
                .post(requestBody)
                .addHeader("Authorization", "Bearer $API_KEY")
                .addHeader("Content-Type", "application/json")
                .build()
            
            Log.i(TAG, "发送API请求: $API_URL")
            
            val response = httpClient.newCall(request).execute()
            
            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: throw Exception("响应体为空")
                Log.i(TAG, "API请求成功，响应长度: ${responseBody.length}")
                return@withContext responseBody
            } else {
                val errorBody = response.body?.string() ?: "未知错误"
                Log.w(TAG, "API请求失败: ${response.code} - $errorBody")
                throw Exception("API请求失败: ${response.code} - $errorBody")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "API请求异常: ${e.message}")
            throw e
        }
    }
    
    /**
     * 解析API响应
     */
    private fun parseApiResponse(responseBody: String): WaterLevelResult {
        try {
            Log.i(TAG, "开始解析API响应")
            val jsonResponse = JSONObject(responseBody)
            
            // 获取AI的回复内容
            val choices = jsonResponse.getJSONArray("choices")
            if (choices.length() == 0) {
                throw Exception("API响应中没有choices")
            }
            
            val firstChoice = choices.getJSONObject(0)
            val message = firstChoice.getJSONObject("message")
            val content = message.getString("content")
            
            Log.i(TAG, "=== AI原始回复 ===")
            Log.i(TAG, content)
            Log.i(TAG, "=================")
            
            // 尝试解析JSON结果
            return try {
                // 清理可能的markdown代码块标记
                var cleanContent = content.trim()
                if (cleanContent.startsWith("```json")) {
                    cleanContent = cleanContent.removePrefix("```json").removeSuffix("```").trim()
                } else if (cleanContent.startsWith("```")) {
                    cleanContent = cleanContent.removePrefix("```").removeSuffix("```").trim()
                }
                
                Log.i(TAG, "清理后的内容: $cleanContent")
                val resultJson = JSONObject(cleanContent)
                
                val reading = resultJson.optDouble("reading", -1.0).toFloat()
                val confidence = resultJson.optDouble("confidence", 0.0).toFloat()
                
                Log.i(TAG, "解析成功: reading=$reading, confidence=$confidence")
                
                WaterLevelResult(
                    waterLevel = reading,
                    confidence = confidence,
                    frameCount = 1,
                    analysis = resultJson.optString("analysis", "无分析信息"),
                    waterSurfaceQuality = resultJson.optString("water_surface_quality", "未知"),
                    rulerVisibility = resultJson.optString("ruler_visibility", "未知"),
                    waveCondition = resultJson.optString("wave_condition", "未知"),
                    processingTime = System.currentTimeMillis(),
                    success = reading > 0,
                    errorMessage = if (reading <= 0) "AI未能识别水尺" else null
                )
            } catch (e: Exception) {
                // 如果JSON解析失败，尝试从文本中提取数字
                Log.w(TAG, "JSON解析失败，尝试文本解析: ${e.message}")
                parseTextResponse(content)
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "解析API响应失败", e)
            throw Exception("解析API响应失败: ${e.message}")
        }
    }
    
    /**
     * 从文本响应中解析结果
     */
    private fun parseTextResponse(content: String): WaterLevelResult {
        // 尝试从文本中提取数字
        val numberRegex = Regex("""(\d+\.?\d*)\s*(?:cm|厘米|centimeter)""", RegexOption.IGNORE_CASE)
        val match = numberRegex.find(content)
        
        val reading = match?.groupValues?.get(1)?.toFloatOrNull() ?: -1f
        val confidence = if (reading > 0) 0.7f else 0f
        
        return WaterLevelResult(
            waterLevel = reading,
            confidence = confidence,
            frameCount = 1,
            analysis = content,
            waterSurfaceQuality = "从文本解析",
            rulerVisibility = "从文本解析",
            waveCondition = "从文本解析",
            processingTime = System.currentTimeMillis(),
            success = reading > 0,
            errorMessage = if (reading <= 0) "无法从响应中提取有效读数" else null
        )
    }
}