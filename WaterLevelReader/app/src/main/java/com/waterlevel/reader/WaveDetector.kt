package com.waterlevel.reader

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import kotlin.math.abs

/**
 * 波浪检测器
 * 检测视频中水线位置的波动，识别波峰和波谷
 */
class WaveDetector {
    
    companion object {
        private const val TAG = "WaveDetector"
    }
    
    /**
     * 检测每帧的水线位置
     */
    fun detectWaterLinePositions(frames: List<FrameData>): List<FrameData> {
        Log.i(TAG, "开始检测 ${frames.size} 帧的水线位置")
        
        return frames.mapIndexed { index, frame ->
            val position = detectWaterLineInFrame(frame.bitmap)
            Log.d(TAG, "帧 $index 水线位置: $position")
            frame.copy(waterLinePosition = position)
        }
    }
    
    /**
     * 在单帧中检测水线位置（像素坐标）
     */
    private fun detectWaterLineInFrame(bitmap: Bitmap): Float {
        val width = bitmap.width
        val height = bitmap.height
        
        // 在图像中间区域搜索水线
        val centerX = width / 2
        val searchWidth = width / 4 // 搜索中间1/4区域
        
        // 在垂直方向上扫描，找到最大梯度变化
        var maxGradient = 0f
        var waterLineY = height / 2f
        
        for (y in 0 until height - 1) {
            var gradientSum = 0f
            var count = 0
            
            for (x in (centerX - searchWidth)..(centerX + searchWidth)) {
                if (x >= 0 && x < width) {
                    val pixel1 = bitmap.getPixel(x, y)
                    val pixel2 = bitmap.getPixel(x, y + 1)
                    
                    // 计算灰度值
                    val gray1 = (Color.red(pixel1) + Color.green(pixel1) + Color.blue(pixel1)) / 3f
                    val gray2 = (Color.red(pixel2) + Color.green(pixel2) + Color.blue(pixel2)) / 3f
                    
                    // 计算梯度
                    gradientSum += abs(gray2 - gray1)
                    count++
                }
            }
            
            val avgGradient = if (count > 0) gradientSum / count else 0f
            if (avgGradient > maxGradient) {
                maxGradient = avgGradient
                waterLineY = y.toFloat()
            }
        }
        
        return waterLineY
    }
    
    /**
     * 识别波峰和波谷
     */
    fun identifyPeaksAndTroughs(frames: List<FrameData>): WaveAnalysis {
        val positions = frames.mapNotNull { it.waterLinePosition }
        
        if (positions.size < 3) {
            Log.w(TAG, "帧数太少，无法识别波浪")
            return WaveAnalysis(
                peakIndices = emptyList(),
                troughIndices = emptyList(),
                averagePosition = positions.firstOrNull() ?: 0f,
                waveAmplitude = 0f
            )
        }
        
        val peaks = mutableListOf<Int>()
        val troughs = mutableListOf<Int>()
        
        // 使用滑动窗口检测局部极值
        val windowSize = minOf(5, positions.size / 3) // 动态窗口大小
        
        for (i in windowSize until positions.size - windowSize) {
            val window = positions.subList(i - windowSize, i + windowSize + 1)
            val current = positions[i]
            
            // 检测波峰（局部最大值）
            if (window.all { it <= current }) {
                peaks.add(i)
            }
            
            // 检测波谷（局部最小值）
            if (window.all { it >= current }) {
                troughs.add(i)
            }
        }
        
        // 计算平均水线位置
        val avgPosition = positions.average().toFloat()
        
        // 计算波浪幅度
        val peakAvg = if (peaks.isNotEmpty()) {
            peaks.map { positions[it] }.average().toFloat()
        } else {
            avgPosition
        }
        
        val troughAvg = if (troughs.isNotEmpty()) {
            troughs.map { positions[it] }.average().toFloat()
        } else {
            avgPosition
        }
        
        val amplitude = abs(peakAvg - troughAvg)
        
        Log.i(TAG, "识别到 ${peaks.size} 个波峰, ${troughs.size} 个波谷")
        Log.i(TAG, "平均位置: $avgPosition, 波浪幅度: $amplitude 像素")
        
        return WaveAnalysis(
            peakIndices = peaks,
            troughIndices = troughs,
            averagePosition = avgPosition,
            waveAmplitude = amplitude
        )
    }
}
