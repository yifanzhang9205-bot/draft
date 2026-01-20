package com.waterlevel.reader

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ApiConnectionTester {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
        
    // 使用您的API配置
    private val apiKey = "sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv"
    // 正确的Base URL
    private val baseUrl = "https://api.bltcy.ai/v1/chat/completions"
    
    suspend fun testConnection(): Boolean = withContext(Dispatchers.IO) {
        try {
            val (success, _) = testConnectionWithDetails()
            success
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun testConnectionWithDetails(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        val log = StringBuilder()
        
        try {
            log.append("【测试开始】\n")
            log.append("时间: ${java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}\n")
            log.append("API地址: $baseUrl\n\n")
            
            log.append("【构建请求】\n")
            val json = JSONObject().apply {
                put("model", "gpt-4o")  // 使用更常见的模型名称
                put("messages", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", "Hello")
                    })
                })
                put("max_tokens", 10)
                put("temperature", 0.7)
            }
            log.append("模型: gpt-4o\n")
            log.append("请求体大小: ${json.toString().length} 字节\n\n")
            
            val requestBody = json.toString().toRequestBody("application/json".toMediaType())
            
            val request = Request.Builder()
                .url(baseUrl)
                .addHeader("Authorization", "Bearer ${apiKey.take(10)}...")
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build()
            
            log.append("【发送请求】\n")
            log.append("正在连接...\n\n")
            
            val response = client.newCall(request).execute()
            val responseTime = System.currentTimeMillis() - startTime
            
            log.append("【响应结果】\n")
            log.append("状态码: ${response.code}\n")
            log.append("响应时间: ${responseTime}ms\n")
            log.append("响应消息: ${response.message}\n\n")
            
            val responseBody = response.body?.string() ?: ""
            
            if (response.isSuccessful) {
                log.append("【成功】\n")
                log.append("响应长度: ${responseBody.length} 字节\n")
                
                try {
                    val jsonResponse = JSONObject(responseBody)
                    if (jsonResponse.has("choices")) {
                        log.append("API响应正常\n")
                    }
                } catch (e: Exception) {
                    log.append("响应内容: ${responseBody.take(200)}\n")
                }
                
                Pair(true, log.toString())
            } else {
                log.append("【失败】\n")
                log.append("错误响应: ${responseBody.take(500)}\n")
                Pair(false, log.toString())
            }
            
        } catch (e: Exception) {
            val responseTime = System.currentTimeMillis() - startTime
            log.append("\n【异常】\n")
            log.append("耗时: ${responseTime}ms\n")
            log.append("异常类型: ${e.javaClass.simpleName}\n")
            log.append("异常信息: ${e.message}\n")
            
            when (e) {
                is java.net.UnknownHostException -> {
                    log.append("\n可能原因:\n")
                    log.append("- 网络未连接\n")
                    log.append("- DNS解析失败\n")
                    log.append("- 无法访问该域名\n")
                }
                is java.net.SocketTimeoutException -> {
                    log.append("\n可能原因:\n")
                    log.append("- 网络速度慢\n")
                    log.append("- 服务器响应超时\n")
                    log.append("- 防火墙阻止\n")
                }
                is javax.net.ssl.SSLException -> {
                    log.append("\n可能原因:\n")
                    log.append("- SSL证书问题\n")
                    log.append("- 系统时间不正确\n")
                }
            }
            
            Log.e("ApiConnectionTester", "测试失败", e)
            Pair(false, log.toString())
        }
    }
}