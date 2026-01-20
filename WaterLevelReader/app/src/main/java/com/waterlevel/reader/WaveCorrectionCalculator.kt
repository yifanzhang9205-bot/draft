package com.waterlevel.reader

import android.util.Log
import kotlin.math.sqrt

/**
 * 波浪修正计算器
 * 根据波峰、波谷读数计算修正后的真实吃水深度
 */
class WaveCorrectionCalculator {
    
    companion object {
        private const val TAG = "WaveCorrectionCalc"
    }
    
    /**
     * 计算修正后的吃水深度
     */
    fun calculateCorrectedDraft(results: List<ReadingResult>): DraftResult {
        
        if (results.isEmpty()) {
            Log.w(TAG, "没有有效的读数结果")
            return DraftResult(
                finalDraft = -1f,
                confidence = 0f,
                peakAverage = 0f,
                troughAverage = 0f,
                waveAmplitude = 0f,
                standardDeviation = 0f,
                sampleCount = 0,
                method = "无数据"
            )
        }
        
        // 分类读数
        val peakReadings = results.filter { it.frameType == FrameType.PEAK }
        val troughReadings = results.filter { it.frameType == FrameType.TROUGH }
        val avgReadings = results.filter { it.frameType == FrameType.AVERAGE }
        
        Log.i(TAG, "读数分类: ${peakReadings.size} 波峰, ${troughReadings.size} 波谷, ${avgReadings.size} 平均")
        
        // 计算各类平均值
        val peakAvg = if (peakReadings.isNotEmpty()) {
            peakReadings.map { it.reading }.average().toFloat()
        } else {
            results.map { it.reading }.average().toFloat()
        }
        
        val troughAvg = if (troughReadings.isNotEmpty()) {
            troughReadings.map { it.reading }.average().toFloat()
        } else {
            results.map { it.reading }.average().toFloat()
        }
        
        // 方法1: 简单平均（波峰+波谷）/2
        val simpleAvg = (peakAvg + troughAvg) / 2
        
        // 方法2: 加权平均（考虑置信度）
        val totalWeight = results.sumOf { it.confidence.toDouble() }.toFloat()
        val weightedAvg = if (totalWeight > 0) {
            results.sumOf { (it.reading * it.confidence).toDouble() }.toFloat() / totalWeight
        } else {
            simpleAvg
        }
        
        // 方法3: 中位数（更稳健）
        val median = calculateMedian(results.map { it.reading })
        
        // 方法4: 去除极值后的平均
        val trimmedMean = calculateTrimmedMean(results.map { it.reading }, 0.2f)
        
        // 计算波浪幅度
        val waveAmplitude = if (peakReadings.isNotEmpty() && troughReadings.isNotEmpty()) {
            peakAvg - troughAvg
        } else {
            0f
        }
        
        // 计算标准差
        val allReadings = results.map { it.reading }
        val stdDev = calculateStdDev(allReadings, weightedAvg)
        
        // 最终读数：优先使用加权平均
        val finalReading = weightedAvg
        
        // 计算置信度
        val finalConfidence = calculateFinalConfidence(
            results = results,
            stdDev = stdDev,
            waveAmplitude = waveAmplitude
        )
        
        Log.i(TAG, "波浪修正结果:")
        Log.i(TAG, "  波峰平均: ${String.format("%.3f", peakAvg)}M")
        Log.i(TAG, "  波谷平均: ${String.format("%.3f", troughAvg)}M")
        Log.i(TAG, "  简单平均: ${String.format("%.3f", simpleAvg)}M")
        Log.i(TAG, "  加权平均: ${String.format("%.3f", weightedAvg)}M")
        Log.i(TAG, "  中位数: ${String.format("%.3f", median)}M")
        Log.i(TAG, "  去极值平均: ${String.format("%.3f", trimmedMean)}M")
        Log.i(TAG, "  波浪幅度: ${String.format("%.3f", waveAmplitude)}M")
        Log.i(TAG, "  标准差: ${String.format("%.3f", stdDev)}M")
        Log.i(TAG, "  最终置信度: ${String.format("%.1f", finalConfidence * 100)}%")
        
        return DraftResult(
            finalDraft = finalReading,
            confidence = finalConfidence,
            peakAverage = peakAvg,
            troughAverage = troughAvg,
            waveAmplitude = waveAmplitude,
            standardDeviation = stdDev,
            sampleCount = results.size,
            method = "波浪修正加权平均"
        )
    }
    
    /**
     * 计算中位数
     */
    private fun calculateMedian(values: List<Float>): Float {
        if (values.isEmpty()) return 0f
        
        val sorted = values.sorted()
        return if (sorted.size % 2 == 0) {
            (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2
        } else {
            sorted[sorted.size / 2]
        }
    }
    
    /**
     * 计算去除极值后的平均值
     */
    private fun calculateTrimmedMean(values: List<Float>, trimPercent: Float): Float {
        if (values.size < 3) return values.average().toFloat()
        
        val sorted = values.sorted()
        val trimCount = (sorted.size * trimPercent).toInt()
        val trimmed = sorted.subList(trimCount, sorted.size - trimCount)
        return if (trimmed.isNotEmpty()) trimmed.average().toFloat() else values.average().toFloat()
    }
    
    /**
     * 计算标准差
     */
    private fun calculateStdDev(values: List<Float>, mean: Float): Float {
        if (values.size < 2) return 0f
        
        val variance = values.map { (it - mean) * (it - mean) }.average()
        return sqrt(variance).toFloat()
    }
    
    /**
     * 计算最终置信度
     */
    private fun calculateFinalConfidence(
        results: List<ReadingResult>,
        stdDev: Float,
        waveAmplitude: Float
    ): Float {
        
        // 基础置信度：平均AI置信度
        val avgConfidence = results.map { it.confidence }.average().toFloat()
        
        // 一致性奖励：标准差越小，一致性越高
        val consistencyBonus = when {
            stdDev < 0.05f -> 0.15f  // 非常一致（<5cm）
            stdDev < 0.10f -> 0.10f  // 一致（<10cm）
            stdDev < 0.20f -> 0.05f  // 较一致（<20cm）
            else -> 0f
        }
        
        // 波浪修正奖励：有明显波峰波谷数据
        val waveCorrectionBonus = when {
            waveAmplitude > 0.10f -> 0.10f  // 明显波浪（>10cm）
            waveAmplitude > 0.05f -> 0.05f  // 轻微波浪（>5cm）
            else -> 0f
        }
        
        // 样本数量奖励
        val sampleBonus = when {
            results.size >= 8 -> 0.10f
            results.size >= 5 -> 0.05f
            else -> 0f
        }
        
        val finalConfidence = (avgConfidence + consistencyBonus + waveCorrectionBonus + sampleBonus)
            .coerceIn(0f, 1f)
        
        Log.d(TAG, "置信度计算: 基础=${String.format("%.2f", avgConfidence)}, " +
                "一致性奖励=${String.format("%.2f", consistencyBonus)}, " +
                "波浪修正奖励=${String.format("%.2f", waveCorrectionBonus)}, " +
                "样本奖励=${String.format("%.2f", sampleBonus)}")
        
        return finalConfidence
    }
}
