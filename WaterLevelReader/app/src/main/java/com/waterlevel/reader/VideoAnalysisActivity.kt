package com.waterlevel.reader

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VideoAnalysisActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "VideoAnalysisActivity"
        private const val FRAME_INTERVAL_MS = 100L // 每100ms提取一帧（10fps）
        private const val MAX_FRAMES = 150 // 最多提取150帧（15秒视频）
        private const val MAX_KEY_FRAMES = 10 // 最多分析10个关键帧
        private const val TARGET_SIZE = 768 // 优化后的图像尺寸
    }
    
    private lateinit var tvStatus: TextView
    private lateinit var tvResult: TextView
    private lateinit var tvConfidence: TextView
    private lateinit var tvFrameCount: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: Button
    
    private lateinit var realApiDetector: RealApiDetector
    private val waveDetector = WaveDetector()
    private val keyFrameSelector = KeyFrameSelector()
    private val waveCorrectionCalculator = WaveCorrectionCalculator()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_analysis)
        
        initViews()
        realApiDetector = RealApiDetector(this)
        
        val videoUriString = intent.getStringExtra("video_uri")
        if (videoUriString != null) {
            val videoUri = Uri.parse(videoUriString)
            analyzeVideo(videoUri)
        } else {
            tvStatus.text = "错误：未找到视频文件"
        }
        
        btnBack.setOnClickListener {
            finish()
        }
    }
    
    private fun initViews() {
        tvStatus = findViewById(R.id.tv_status)
        tvResult = findViewById(R.id.tv_result)
        tvConfidence = findViewById(R.id.tv_confidence)
        tvFrameCount = findViewById(R.id.tv_frame_count)
        progressBar = findViewById(R.id.progress_bar)
        btnBack = findViewById(R.id.btn_back)
    }
    
    private fun analyzeVideo(videoUri: Uri) {
        lifecycleScope.launch {
            try {
                tvStatus.text = "正在提取视频帧..."
                progressBar.visibility = android.view.View.VISIBLE
                
                // 真实的视频分析
                val result = performRealAnalysis(videoUri)
                displayResult(result)
                
            } catch (e: Exception) {
                Log.e(TAG, "视频分析失败", e)
                withContext(Dispatchers.Main) {
                    progressBar.visibility = android.view.View.GONE
                    tvStatus.text = "分析失败: ${e.message}"
                }
            }
        }
    }
    
    /**
     * 真实的视频分析实现 - 带波浪修正
     */
    private suspend fun performRealAnalysis(videoUri: Uri): WaterLevelResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        
        // 步骤1: 提取所有帧
        withContext(Dispatchers.Main) {
            tvStatus.text = "正在提取视频帧..."
        }
        val allFrames = extractAllFrames(videoUri)
        Log.i(TAG, "提取了 ${allFrames.size} 帧")
        
        if (allFrames.isEmpty()) {
            return@withContext WaterLevelResult(
                waterLevel = -1f,
                confidence = 0f,
                frameCount = 0,
                analysis = "无法从视频中提取帧",
                success = false
            )
        }
        
        // 步骤2: 检测每帧的水线位置
        withContext(Dispatchers.Main) {
            tvStatus.text = "正在检测水线位置..."
        }
        val framesWithWaterLine = waveDetector.detectWaterLinePositions(allFrames)
        
        // 步骤3: 识别波峰和波谷
        withContext(Dispatchers.Main) {
            tvStatus.text = "正在分析波浪..."
        }
        val waveAnalysis = waveDetector.identifyPeaksAndTroughs(framesWithWaterLine)
        
        // 步骤4: 选择关键帧
        withContext(Dispatchers.Main) {
            tvStatus.text = "正在选择关键帧..."
        }
        val keyFrames = keyFrameSelector.selectKeyFrames(
            framesWithWaterLine,
            waveAnalysis,
            MAX_KEY_FRAMES
        )
        
        Log.i(TAG, "选择了 ${keyFrames.size} 个关键帧进行AI分析")
        
        // 步骤5: AI分析关键帧
        val readingResults = mutableListOf<ReadingResult>()
        keyFrames.forEachIndexed { index, (frame, frameType) ->
            try {
                withContext(Dispatchers.Main) {
                    tvStatus.text = "正在分析第 ${index + 1}/${keyFrames.size} 帧..."
                }
                
                // 优化图像
                val optimizedFrame = optimizeImageForAI(frame.bitmap)
                
                // AI分析
                val result = realApiDetector.analyzeWaterLevel(optimizedFrame)
                
                Log.i(TAG, "=== 帧 $index ($frameType) 分析结果 ===")
                Log.i(TAG, "成功: ${result.success}")
                Log.i(TAG, "读数: ${result.waterLevel}M")
                Log.i(TAG, "置信度: ${result.confidence}")
                
                if (result.success && result.waterLevel > 0) {
                    readingResults.add(ReadingResult(
                        timestamp = frame.timestamp,
                        reading = result.waterLevel,
                        confidence = result.confidence,
                        waterLinePixel = frame.waterLinePosition ?: 0f,
                        frameType = frameType
                    ))
                    Log.i(TAG, "✓ 帧 $index 分析成功并添加到结果")
                } else {
                    Log.w(TAG, "✗ 帧 $index 分析失败: ${result.errorMessage}")
                }
                
                optimizedFrame.recycle()
                
            } catch (e: Exception) {
                Log.e(TAG, "帧 $index 分析异常", e)
            }
        }
        
        // 释放所有帧的bitmap
        allFrames.forEach { it.bitmap.recycle() }
        
        // 步骤6: 波浪修正计算
        if (readingResults.isEmpty()) {
            return@withContext WaterLevelResult(
                waterLevel = -1f,
                confidence = 0f,
                frameCount = allFrames.size,
                analysis = "所有帧都未能成功识别水位",
                success = false,
                errorMessage = "请确保视频中包含清晰的水尺刻度"
            )
        }
        
        withContext(Dispatchers.Main) {
            tvStatus.text = "正在计算波浪修正..."
        }
        
        val draftResult = waveCorrectionCalculator.calculateCorrectedDraft(readingResults)
        
        val processingTime = System.currentTimeMillis() - startTime
        Log.i(TAG, "视频分析完成，耗时: ${processingTime}ms")
        
        // 构建详细分析信息
        val analysisText = buildAnalysisText(draftResult, waveAnalysis, readingResults)
        
        WaterLevelResult(
            waterLevel = draftResult.finalDraft,
            confidence = draftResult.confidence,
            frameCount = allFrames.size,
            analysis = analysisText,
            waterSurfaceQuality = if (draftResult.waveAmplitude > 0.1f) "波浪" else "平静",
            rulerVisibility = "清晰",
            waveCondition = when {
                draftResult.waveAmplitude > 0.2f -> "大波浪"
                draftResult.waveAmplitude > 0.1f -> "中等波浪"
                draftResult.waveAmplitude > 0.05f -> "小波浪"
                else -> "无波浪"
            },
            processingTime = processingTime,
            success = true
        )
    }
    
    /**
     * 提取所有帧（高频采样）
     */
    private fun extractAllFrames(videoUri: Uri): List<FrameData> {
        val frames = mutableListOf<FrameData>()
        val retriever = MediaMetadataRetriever()
        
        try {
            retriever.setDataSource(this, videoUri)
            
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val durationMs = durationStr?.toLongOrNull() ?: 0L
            
            if (durationMs == 0L) {
                Log.w(TAG, "无法获取视频时长")
                return frames
            }
            
            Log.i(TAG, "视频时长: ${durationMs}ms")
            
            // 计算实际提取的帧数
            val frameCount = minOf(MAX_FRAMES, (durationMs / FRAME_INTERVAL_MS).toInt())
            
            for (i in 0 until frameCount) {
                val timeMs = i * FRAME_INTERVAL_MS
                val timeUs = timeMs * 1000
                
                val bitmap = retriever.getFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST
                )
                
                if (bitmap != null) {
                    frames.add(FrameData(
                        timestamp = timeMs,
                        bitmap = bitmap
                    ))
                }
            }
            
            Log.i(TAG, "成功提取 ${frames.size} 帧")
            
        } catch (e: Exception) {
            Log.e(TAG, "提取视频帧失败", e)
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                Log.e(TAG, "释放MediaMetadataRetriever失败", e)
            }
        }
        
        return frames
    }
    
    /**
     * 优化图像尺寸以降低API成本
     */
    private fun optimizeImageForAI(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= TARGET_SIZE && height <= TARGET_SIZE) {
            return bitmap
        }
        
        val scale = TARGET_SIZE.toFloat() / maxOf(width, height)
        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()
        
        Log.d(TAG, "优化图像: ${width}x${height} -> ${newWidth}x${newHeight}")
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
    
    /**
     * 构建详细分析文本
     */
    private fun buildAnalysisText(
        draftResult: DraftResult,
        waveAnalysis: WaveAnalysis,
        readingResults: List<ReadingResult>
    ): String {
        return buildString {
            append("波浪修正分析:\n")
            append("- 波峰平均: ${String.format("%.3f", draftResult.peakAverage)}M\n")
            append("- 波谷平均: ${String.format("%.3f", draftResult.troughAverage)}M\n")
            append("- 波浪幅度: ${String.format("%.3f", draftResult.waveAmplitude)}M\n")
            append("- 标准差: ${String.format("%.3f", draftResult.standardDeviation)}M\n")
            append("- 分析帧数: ${draftResult.sampleCount}\n")
            append("- 计算方法: ${draftResult.method}")
        }
    }
    
    private suspend fun displayResult(result: WaterLevelResult) = withContext(Dispatchers.Main) {
        progressBar.visibility = android.view.View.GONE
        
        if (result.success && result.waterLevel > 0) {
            tvStatus.text = "分析完成"
            tvResult.text = "水位读数: ${String.format("%.3f", result.waterLevel)} M"
            tvConfidence.text = "置信度: ${String.format("%.1f", result.confidence * 100)}%"
            tvFrameCount.text = "总帧数: ${result.frameCount}"
        } else {
            tvStatus.text = "未检测到水尺"
            tvResult.text = result.errorMessage ?: "请确保视频中包含清晰的水尺刻度"
            tvConfidence.text = ""
            tvFrameCount.text = "尝试帧数: ${result.frameCount}"
        }
    }
}
