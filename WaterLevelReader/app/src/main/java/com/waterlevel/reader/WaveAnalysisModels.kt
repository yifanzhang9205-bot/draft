package com.waterlevel.reader

import android.graphics.Bitmap

/**
 * 帧数据
 */
data class FrameData(
    val timestamp: Long,              // 时间戳（毫秒）
    val bitmap: Bitmap,               // 图像
    var waterLinePosition: Float? = null  // 水线位置（像素坐标）
)

/**
 * 波浪分析结果
 */
data class WaveAnalysis(
    val peakIndices: List<Int>,       // 波峰帧索引
    val troughIndices: List<Int>,     // 波谷帧索引
    val averagePosition: Float,       // 平均水线位置
    val waveAmplitude: Float          // 波浪幅度（像素）
)

/**
 * 帧类型
 */
enum class FrameType {
    PEAK,      // 波峰
    TROUGH,    // 波谷
    AVERAGE    // 平均
}

/**
 * 读数结果
 */
data class ReadingResult(
    val timestamp: Long,
    val reading: Float,               // AI读数（米）
    val confidence: Float,
    val waterLinePixel: Float,        // 水线像素位置
    val frameType: FrameType          // 帧类型
)

/**
 * 最终吃水结果
 */
data class DraftResult(
    val finalDraft: Float,            // 最终吃水（米）
    val confidence: Float,            // 置信度
    val peakAverage: Float,           // 波峰平均
    val troughAverage: Float,         // 波谷平均
    val waveAmplitude: Float,         // 波浪幅度（米）
    val standardDeviation: Float,     // 标准差
    val sampleCount: Int,             // 样本数
    val method: String                // 计算方法
)
