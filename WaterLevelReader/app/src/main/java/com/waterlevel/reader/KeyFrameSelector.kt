package com.waterlevel.reader

import android.util.Log
import kotlin.math.abs
import kotlin.math.min

/**
 * 关键帧选择器
 * 从所有帧中选择最有代表性的帧进行AI分析
 */
class KeyFrameSelector {
    
    companion object {
        private const val TAG = "KeyFrameSelector"
    }
    
    /**
     * 选择关键帧进行AI分析
     */
    fun selectKeyFrames(
        frames: List<FrameData>,
        waveAnalysis: WaveAnalysis,
        maxFrames: Int = 10
    ): List<Pair<FrameData, FrameType>> {
        
        Log.i(TAG, "从 ${frames.size} 帧中选择最多 $maxFrames 个关键帧")
        
        val keyFrames = mutableListOf<Pair<FrameData, FrameType>>()
        
        // 策略1: 选择波峰帧
        val peakFrames = waveAnalysis.peakIndices.mapNotNull { index ->
            frames.getOrNull(index)?.let { it to FrameType.PEAK }
        }
        
        // 策略2: 选择波谷帧
        val troughFrames = waveAnalysis.troughIndices.mapNotNull { index ->
            frames.getOrNull(index)?.let { it to FrameType.TROUGH }
        }
        
        // 策略3: 选择接近平均位置的帧
        val avgFrames = frames.mapIndexedNotNull { index, frame ->
            frame.waterLinePosition?.let { pos ->
                if (abs(pos - waveAnalysis.averagePosition) < 10f) {
                    frame to FrameType.AVERAGE
                } else null
            }
        }
        
        // 组合策略：波峰、波谷、平均各选几帧
        val peaksToSelect = min(3, peakFrames.size)
        val troughsToSelect = min(3, troughFrames.size)
        val avgsToSelect = min(4, avgFrames.size)
        
        // 均匀选择
        keyFrames.addAll(selectEvenly(peakFrames, peaksToSelect))
        keyFrames.addAll(selectEvenly(troughFrames, troughsToSelect))
        keyFrames.addAll(selectEvenly(avgFrames, avgsToSelect))
        
        // 如果关键帧不足，补充一些均匀分布的帧
        if (keyFrames.size < maxFrames) {
            val remaining = maxFrames - keyFrames.size
            val existingIndices = keyFrames.map { frames.indexOf(it.first) }.toSet()
            val additionalFrames = frames.filterIndexed { index, _ ->
                index !in existingIndices
            }.let { selectEvenly(it.map { it to FrameType.AVERAGE }, remaining) }
            keyFrames.addAll(additionalFrames)
        }
        
        // 限制总数并按时间排序
        val result = keyFrames.take(maxFrames).sortedBy { it.first.timestamp }
        
        Log.i(TAG, "选择了 ${result.size} 个关键帧: " +
                "${result.count { it.second == FrameType.PEAK }} 波峰, " +
                "${result.count { it.second == FrameType.TROUGH }} 波谷, " +
                "${result.count { it.second == FrameType.AVERAGE }} 平均")
        
        return result
    }
    
    /**
     * 从列表中均匀选择指定数量的元素
     */
    private fun <T> selectEvenly(items: List<T>, count: Int): List<T> {
        if (items.size <= count) return items
        if (count == 0) return emptyList()
        
        val step = items.size.toFloat() / count
        return (0 until count).map { i ->
            items[(i * step).toInt()]
        }
    }
}
