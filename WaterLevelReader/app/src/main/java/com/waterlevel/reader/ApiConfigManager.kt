package com.waterlevel.reader

import android.content.Context
import android.util.Log

/**
 * API配置管理器
 * 统一管理不同AI服务的配置和切换
 */
class ApiConfigManager(private val context: Context) {
    
    companion object {
        private const val TAG = "ApiConfigManager"
        
        // 默认配置
        private const val DEFAULT_SERVICE = "demo"
        private const val DEFAULT_API_KEY = "demo_key"
        
        // API端点
        private const val OPENAI_API_URL = "https://api.openai.com/v1/chat/completions"
        private const val CLAUDE_API_URL = "https://api.anthropic.com/v1/messages"
        private const val GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-pro-vision:generateContent"
    }
    
    // 当前配置
    var apiKey: String = DEFAULT_API_KEY
        private set
    
    var serviceType: String = DEFAULT_SERVICE
        private set
    
    var apiUrl: String = ""
        private set
    
    var modelName: String = ""
        private set
    
    /**
     * 配置API服务
     */
    fun configureApi(
        apiKey: String,
        serviceType: String = "openai",
        customUrl: String? = null,
        channelGroup: String = "origin" // 新增渠道分组参数
    ) {
        this.apiKey = apiKey
        this.serviceType = serviceType.lowercase()
        
        when (this.serviceType) {
            "openai" -> {
                this.apiUrl = customUrl ?: OPENAI_API_URL
                this.modelName = "gpt-4-vision-preview"
            }
            
            "claude" -> {
                this.apiUrl = customUrl ?: CLAUDE_API_URL
                this.modelName = "claude-3-5-sonnet-20241022"
            }
            
            "gemini" -> {
                this.apiUrl = customUrl ?: GEMINI_API_URL
                this.modelName = "gemini-1.5-pro-vision-latest"
            }
            
            "proxy" -> {
                // 代理服务配置
                this.apiUrl = customUrl ?: "https://api.bitcy.ai/v1/chat/completions"
                this.modelName = "gpt-4-vision-preview"
                this.channelGroup = channelGroup
            }
            
            "demo" -> {
                this.apiUrl = ""
                this.modelName = "demo-model"
            }
            
            else -> {
                Log.w(TAG, "不支持的服务类型: $serviceType，使用演示模式")
                this.serviceType = "demo"
                this.apiUrl = ""
                this.modelName = "demo-model"
            }
        }
        
        Log.i(TAG, "API配置完成: 服务=${this.serviceType}, 模型=${this.modelName}, 渠道=${channelGroup}")
    }
    
    // 新增渠道分组属性
    var channelGroup: String = "origin"
        private set
    
    /**
     * 检查是否为演示模式
     */
    fun isDemoMode(): Boolean {
        return serviceType == "demo" || apiKey == DEFAULT_API_KEY
    }
    
    /**
     * 获取API配置信息
     */
    fun getConfigInfo(): ApiConfig {
        return ApiConfig(
            serviceType = serviceType,
            apiKey = if (isDemoMode()) "演示模式" else "${apiKey.take(8)}...",
            apiUrl = apiUrl,
            modelName = modelName,
            isDemoMode = isDemoMode()
        )
    }
    
    /**
     * 验证API配置
     */
    fun validateConfig(): ValidationResult {
        return when {
            isDemoMode() -> ValidationResult(
                isValid = true,
                message = "演示模式 - 将使用模拟数据"
            )
            
            apiKey.isBlank() -> ValidationResult(
                isValid = false,
                message = "API密钥不能为空"
            )
            
            apiKey.length < 10 -> ValidationResult(
                isValid = false,
                message = "API密钥格式不正确"
            )
            
            apiUrl.isBlank() -> ValidationResult(
                isValid = false,
                message = "API端点URL不能为空"
            )
            
            else -> ValidationResult(
                isValid = true,
                message = "配置验证通过"
            )
        }
    }
}

/**
 * API配置信息
 */
data class ApiConfig(
    val serviceType: String,
    val apiKey: String,
    val apiUrl: String,
    val modelName: String,
    val isDemoMode: Boolean
)

/**
 * 配置验证结果
 */
data class ValidationResult(
    val isValid: Boolean,
    val message: String
)