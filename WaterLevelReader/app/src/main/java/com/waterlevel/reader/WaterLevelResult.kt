package com.waterlevel.reader

/**
 * 统一的水位检测结果数据类
 */
data class WaterLevelResult(
    val waterLevel: Float,           // 水位读数(cm) - 主要结果
    val confidence: Float,           // 置信度(0-1)
    val frameCount: Int = 0,         // 分析帧数
    val reading: Float = waterLevel, // 读数值(cm) - 兼容性字段
    val analysis: String = "",       // 分析过程描述
    val waterSurfaceQuality: String = "良好", // 水面质量
    val rulerVisibility: String = "清晰",     // 水尺可见度
    val waveCondition: String = "平静",       // 波浪条件
    val processingTime: Long = 0L,   // 处理时间
    val success: Boolean = true,     // 是否成功
    val errorMessage: String? = null // 错误信息
)

/**
 * 商业分析结果数据类
 */
data class CommercialAnalysisResult(
    val waterLevel: Float,           // 水位读数
    val confidence: Float,           // 置信度
    val environment: String,         // 环境条件
    val cost: Float                  // 分析费用
)