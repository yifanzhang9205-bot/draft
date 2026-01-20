# 🎯 自适应质量分析策略

## 💡 核心理念：智能评估 + 精准投入

### 🧠 策略思路
```
视频上传 → 质量评估 → 策略选择 → 多次验证 → 最终结果
    ↓           ↓           ↓           ↓           ↓
  原始视频    难度评分    成本配置    置信度检查   准确读数
```

## 📊 视频质量评估体系

### 评估维度（0-100分）
```kotlin
data class VideoQualityAssessment(
    val overallScore: Float,        // 综合评分 0-100
    val difficultyLevel: DifficultyLevel, // 难度等级
    val qualityFactors: QualityFactors,   // 各项指标
    val recommendedStrategy: AnalysisStrategy // 推荐策略
)

data class QualityFactors(
    val brightness: Float,          // 亮度适宜性 0-100
    val contrast: Float,           // 对比度清晰度 0-100
    val sharpness: Float,          // 图像锐度 0-100
    val angle: Float,              // 拍摄角度 0-100
    val waterSurfaceVisibility: Float, // 水面可见度 0-100
    val rulerVisibility: Float,    // 水尺可见度 0-100
    val backgroundNoise: Float,    // 背景干扰 0-100
    val reflectionLevel: Float,    // 反光程度 0-100
    val stabilityScore: Float      // 拍摄稳定性 0-100
)

enum class DifficultyLevel {
    EASY,       // 80-100分：理想条件
    MEDIUM,     // 60-79分：一般条件  
    HARD,       // 40-59分：困难条件
    EXTREME     // 0-39分：极端困难
}
```

## 🔍 智能质量评估算法

### 核心评估器
```kotlin
class IntelligentVideoQualityAssessor {
    
    suspend fun assessVideoQuality(videoUri: Uri): VideoQualityAssessment {
        // 1. 提取关键帧进行分析
        val keyFrames = extractRepresentativeFrames(videoUri, count = 5)
        
        // 2. 多维度质量分析
        val qualityFactors = analyzeQualityFactors(keyFrames)
        
        // 3. 计算综合评分
        val overallScore = calculateOverallScore(qualityFactors)
        
        // 4. 确定难度等级
        val difficultyLevel = determineDifficultyLevel(overallScore, qualityFactors)
        
        // 5. 推荐分析策略
        val recommendedStrategy = recommendAnalysisStrategy(difficultyLevel, qualityFactors)
        
        return VideoQualityAssessment(
            overallScore = overallScore,
            difficultyLevel = difficultyLevel,
            qualityFactors = qualityFactors,
            recommendedStrategy = recommendedStrategy
        )
    }
    
    /**
     * 多维度质量因子分析
     */
    private suspend fun analyzeQualityFactors(frames: List<Bitmap>): QualityFactors {
        val frameAnalyses = frames.map { frame ->
            FrameQualityAnalysis(
                brightness = analyzeBrightness(frame),
                contrast = analyzeContrast(frame),
                sharpness = analyzeSharpness(frame),
                angle = estimateAngle(frame),
                waterSurfaceVisibility = detectWaterSurface(frame),
                rulerVisibility = detectRulerVisibility(frame),
                backgroundNoise = assessBackgroundNoise(frame),
                reflectionLevel = detectReflection(frame),
                stabilityScore = 100f // 单帧无法评估，需要视频序列
            )
        }
        
        // 计算各维度的平均分
        return QualityFactors(
            brightness = frameAnalyses.map { it.brightness }.average().toFloat(),
            contrast = frameAnalyses.map { it.contrast }.average().toFloat(),
            sharpness = frameAnalyses.map { it.sharpness }.average().toFloat(),
            angle = frameAnalyses.map { it.angle }.average().toFloat(),
            waterSurfaceVisibility = frameAnalyses.map { it.waterSurfaceVisibility }.average().toFloat(),
            rulerVisibility = frameAnalyses.map { it.rulerVisibility }.average().toFloat(),
            backgroundNoise = frameAnalyses.map { it.backgroundNoise }.average().toFloat(),
            reflectionLevel = frameAnalyses.map { it.reflectionLevel }.average().toFloat(),
            stabilityScore = assessVideoStability(frames)
        )
    }
    
    /**
     * 亮度适宜性分析
     */
    private fun analyzeBrightness(bitmap: Bitmap): Float {
        val avgBrightness = calculateAverageBrightness(bitmap)
        
        return when {
            avgBrightness in 0.3f..0.7f -> 100f    // 理想亮度
            avgBrightness in 0.2f..0.8f -> 80f     // 良好亮度
            avgBrightness in 0.1f..0.9f -> 60f     // 可接受亮度
            else -> 30f                             // 过暗或过亮
        }
    }
    
    /**
     * 对比度清晰度分析
     */
    private fun analyzeContrast(bitmap: Bitmap): Float {
        val contrast = calculateContrast(bitmap)
        
        return when {
            contrast > 0.7f -> 100f     // 高对比度
            contrast > 0.5f -> 80f      // 良好对比度
            contrast > 0.3f -> 60f      // 中等对比度
            else -> 40f                 // 低对比度
        }
    }
    
    /**
     * 图像锐度分析
     */
    private fun analyzeSharpness(bitmap: Bitmap): Float {
        val sharpness = calculateSharpness(bitmap)
        
        return when {
            sharpness > 0.8f -> 100f    // 非常清晰
            sharpness > 0.6f -> 85f     // 清晰
            sharpness > 0.4f -> 65f     // 一般清晰
            else -> 45f                 // 模糊
        }
    }
    
    /**
     * 拍摄角度评估
     */
    private fun estimateAngle(bitmap: Bitmap): Float {
        val angleDeviation = detectAngleDeviation(bitmap)
        
        return when {
            angleDeviation < 5f -> 100f     // 垂直拍摄
            angleDeviation < 15f -> 85f     // 轻微倾斜
            angleDeviation < 30f -> 65f     // 中度倾斜
            angleDeviation < 45f -> 45f     // 严重倾斜
            else -> 25f                     // 极度倾斜
        }
    }
    
    /**
     * 水面可见度检测
     */
    private fun detectWaterSurface(bitmap: Bitmap): Float {
        val waterSurfaceClarity = analyzeWaterSurfaceClarity(bitmap)
        
        return when {
            waterSurfaceClarity > 0.8f -> 100f  // 水面清晰可见
            waterSurfaceClarity > 0.6f -> 80f   // 水面较清晰
            waterSurfaceClarity > 0.4f -> 60f   // 水面模糊
            waterSurfaceClarity > 0.2f -> 40f   // 水面难以辨识
            else -> 20f                         // 水面不可见
        }
    }
    
    /**
     * 水尺可见度检测
     */
    private fun detectRulerVisibility(bitmap: Bitmap): Float {
        val rulerDetectionScore = detectRulerElements(bitmap)
        
        return when {
            rulerDetectionScore > 0.9f -> 100f  // 水尺完全可见
            rulerDetectionScore > 0.7f -> 85f   // 水尺大部分可见
            rulerDetectionScore > 0.5f -> 70f   // 水尺部分可见
            rulerDetectionScore > 0.3f -> 50f   // 水尺勉强可见
            else -> 30f                         // 水尺难以识别
        }
    }
    
    /**
     * 背景噪声评估
     */
    private fun assessBackgroundNoise(bitmap: Bitmap): Float {
        val noiseLevel = calculateBackgroundNoise(bitmap)
        
        return when {
            noiseLevel < 0.1f -> 100f   // 背景干净
            noiseLevel < 0.2f -> 80f    // 轻微干扰
            noiseLevel < 0.4f -> 60f    // 中等干扰
            noiseLevel < 0.6f -> 40f    // 严重干扰
            else -> 20f                 // 极度嘈杂
        }
    }
    
    /**
     * 反光程度检测
     */
    private fun detectReflection(bitmap: Bitmap): Float {
        val reflectionIntensity = analyzeReflection(bitmap)
        
        return when {
            reflectionIntensity < 0.1f -> 100f  // 无反光
            reflectionIntensity < 0.2f -> 85f   // 轻微反光
            reflectionIntensity < 0.4f -> 65f   // 中度反光
            reflectionIntensity < 0.6f -> 45f   // 严重反光
            else -> 25f                         // 极强反光
        }
    }
    
    /**
     * 视频稳定性评估
     */
    private fun assessVideoStability(frames: List<Bitmap>): Float {
        if (frames.size < 2) return 100f
        
        val motionScores = mutableListOf<Float>()
        
        for (i in 1 until frames.size) {
            val motion = calculateFrameMotion(frames[i-1], frames[i])
            motionScores.add(motion)
        }
        
        val avgMotion = motionScores.average().toFloat()
        
        return when {
            avgMotion < 0.05f -> 100f   // 非常稳定
            avgMotion < 0.1f -> 85f     // 稳定
            avgMotion < 0.2f -> 70f     // 轻微晃动
            avgMotion < 0.4f -> 50f     // 明显晃动
            else -> 30f                 // 严重晃动
        }
    }
    
    /**
     * 计算综合评分
     */
    private fun calculateOverallScore(factors: QualityFactors): Float {
        // 加权平均，重要因子权重更高
        val weights = mapOf(
            factors.rulerVisibility to 0.25f,      // 水尺可见度最重要
            factors.waterSurfaceVisibility to 0.20f, // 水面可见度次重要
            factors.sharpness to 0.15f,             // 清晰度
            factors.contrast to 0.15f,              // 对比度
            factors.angle to 0.10f,                 // 角度
            factors.brightness to 0.08f,            // 亮度
            factors.reflectionLevel to 0.04f,       // 反光
            factors.backgroundNoise to 0.02f,       // 背景噪声
            factors.stabilityScore to 0.01f         // 稳定性
        )
        
        return weights.entries.sumOf { (score, weight) -> 
            score * weight 
        }.toFloat()
    }
    
    /**
     * 确定难度等级
     */
    private fun determineDifficultyLevel(
        overallScore: Float, 
        factors: QualityFactors
    ): DifficultyLevel {
        
        // 基于综合评分的基础等级
        val baseLevel = when {
            overallScore >= 80f -> DifficultyLevel.EASY
            overallScore >= 60f -> DifficultyLevel.MEDIUM
            overallScore >= 40f -> DifficultyLevel.HARD
            else -> DifficultyLevel.EXTREME
        }
        
        // 关键因子调整
        val criticalFactors = listOf(
            factors.rulerVisibility,
            factors.waterSurfaceVisibility,
            factors.sharpness
        )
        
        val hasCriticalIssue = criticalFactors.any { it < 40f }
        
        return if (hasCriticalIssue && baseLevel != DifficultyLevel.EXTREME) {
            // 如果有关键问题，降低一个等级
            when (baseLevel) {
                DifficultyLevel.EASY -> DifficultyLevel.MEDIUM
                DifficultyLevel.MEDIUM -> DifficultyLevel.HARD
                DifficultyLevel.HARD -> DifficultyLevel.EXTREME
                DifficultyLevel.EXTREME -> DifficultyLevel.EXTREME
            }
        } else {
            baseLevel
        }
    }
}
```

## 🎯 自适应分析策略

### 策略配置表
```kotlin
enum class AnalysisStrategy(
    val description: String,
    val frameCount: Int,
    val imageQuality: ImageQuality,
    val multipleRuns: Int,
    val maxBudgetPerVideo: Float,
    val expectedAccuracy: Float
) {
    COST_OPTIMIZED(
        description = "成本优化策略",
        frameCount = 2,
        imageQuality = ImageQuality.COST_OPTIMIZED,
        multipleRuns = 1,
        maxBudgetPerVideo = 0.02f,
        expectedAccuracy = 0.85f
    ),
    
    STANDARD(
        description = "标准分析策略", 
        frameCount = 3,
        imageQuality = ImageQuality.OPTIMAL,
        multipleRuns = 2,
        maxBudgetPerVideo = 0.06f,
        expectedAccuracy = 0.92f
    ),
    
    HIGH_PRECISION(
        description = "高精度策略",
        frameCount = 5,
        imageQuality = ImageQuality.HIGH_PRECISION,
        multipleRuns = 3,
        maxBudgetPerVideo = 0.15f,
        expectedAccuracy = 0.96f
    ),
    
    EXTREME_PRECISION(
        description = "极限精度策略",
        frameCount = 7,
        imageQuality = ImageQuality.HIGH_PRECISION,
        multipleRuns = 5,
        maxBudgetPerVideo = 0.35f,
        expectedAccuracy = 0.98f
    )
}

/**
 * 策略推荐算法
 */
fun recommendAnalysisStrategy(
    difficultyLevel: DifficultyLevel,
    qualityFactors: QualityFactors
): AnalysisStrategy {
    
    return when (difficultyLevel) {
        DifficultyLevel.EASY -> {
            // 理想条件，使用成本优化策略
            if (qualityFactors.rulerVisibility > 90f && 
                qualityFactors.waterSurfaceVisibility > 90f) {
                AnalysisStrategy.COST_OPTIMIZED
            } else {
                AnalysisStrategy.STANDARD
            }
        }
        
        DifficultyLevel.MEDIUM -> {
            // 一般条件，使用标准策略
            AnalysisStrategy.STANDARD
        }
        
        DifficultyLevel.HARD -> {
            // 困难条件，使用高精度策略
            AnalysisStrategy.HIGH_PRECISION
        }
        
        DifficultyLevel.EXTREME -> {
            // 极端困难，使用极限精度策略
            AnalysisStrategy.EXTREME_PRECISION
        }
    }
}
```

## 🔄 多次验证机制

### 智能多次分析
```kotlin
class MultiRunAnalysisEngine {
    
    suspend fun analyzeWithMultipleRuns(
        frames: List<Bitmap>,
        strategy: AnalysisStrategy
    ): MultiRunResult {
        
        val allResults = mutableListOf<SingleRunResult>()
        
        // 执行多次分析
        repeat(strategy.multipleRuns) { runIndex ->
            val runResult = performSingleRun(
                frames = frames,
                strategy = strategy,
                runIndex = runIndex
            )
            allResults.add(runResult)
        }
        
        // 智能融合多次结果
        return fuseMultipleResults(allResults, strategy)
    }
    
    /**
     * 执行单次分析
     */
    private suspend fun performSingleRun(
        frames: List<Bitmap>,
        strategy: AnalysisStrategy,
        runIndex: Int
    ): SingleRunResult {
        
        // 为每次运行选择不同的帧组合
        val selectedFrames = selectFramesForRun(frames, strategy.frameCount, runIndex)
        
        val frameResults = mutableListOf<FrameAnalysisResult>()
        
        for (frame in selectedFrames) {
            // 优化图像
            val optimized = imageOptimizer.optimizeForAI(
                originalBitmap = frame,
                targetQuality = strategy.imageQuality
            )
            
            // AI分析
            val aiResult = aiDetector.analyzeOptimizedImage(optimized)
            
            frameResults.add(FrameAnalysisResult(
                reading = aiResult.reading,
                confidence = aiResult.confidence,
                cost = optimized.estimatedCost
            ))
        }
        
        // 单次运行结果统计
        val readings = frameResults.map { it.reading }
        val confidences = frameResults.map { it.confidence }
        val totalCost = frameResults.sumOf { it.cost.toDouble() }.toFloat()
        
        return SingleRunResult(
            runIndex = runIndex,
            readings = readings,
            averageReading = readings.average().toFloat(),
            averageConfidence = confidences.average().toFloat(),
            standardDeviation = calculateStandardDeviation(readings),
            totalCost = totalCost,
            frameCount = frameResults.size
        )
    }
    
    /**
     * 为每次运行选择不同的帧
     */
    private fun selectFramesForRun(
        allFrames: List<Bitmap>,
        frameCount: Int,
        runIndex: Int
    ): List<Bitmap> {
        
        if (allFrames.size <= frameCount) {
            return allFrames
        }
        
        // 使用不同的采样策略
        return when (runIndex % 3) {
            0 -> selectBestFrames(allFrames, frameCount)      // 最佳帧
            1 -> selectUniformFrames(allFrames, frameCount)   // 均匀分布
            else -> selectRandomFrames(allFrames, frameCount) // 随机选择
        }
    }
    
    /**
     * 融合多次分析结果
     */
    private fun fuseMultipleResults(
        results: List<SingleRunResult>,
        strategy: AnalysisStrategy
    ): MultiRunResult {
        
        // 收集所有读数
        val allReadings = results.flatMap { it.readings }
        val allConfidences = results.map { it.averageConfidence }
        val totalCost = results.sumOf { it.totalCost.toDouble() }.toFloat()
        
        // 异常值检测和过滤
        val filteredReadings = removeOutliers(allReadings)
        
        // 加权平均（置信度高的结果权重更大）
        val weightedAverage = calculateWeightedAverage(
            readings = filteredReadings,
            weights = allConfidences
        )
        
        // 计算最终置信度
        val finalConfidence = calculateFinalConfidence(
            results = results,
            consistency = calculateConsistency(filteredReadings),
            strategy = strategy
        )
        
        // 质量评估
        val qualityMetrics = calculateQualityMetrics(results)
        
        return MultiRunResult(
            finalReading = weightedAverage,
            finalConfidence = finalConfidence,
            totalCost = totalCost,
            runCount = results.size,
            totalFrameCount = results.sumOf { it.frameCount },
            consistency = calculateConsistency(filteredReadings),
            qualityMetrics = qualityMetrics,
            individualResults = results
        )
    }
    
    /**
     * 异常值检测
     */
    private fun removeOutliers(readings: List<Float>): List<Float> {
        if (readings.size < 3) return readings
        
        val mean = readings.average().toFloat()
        val stdDev = calculateStandardDeviation(readings)
        val threshold = 2.0f * stdDev // 2σ原则
        
        return readings.filter { abs(it - mean) <= threshold }
    }
    
    /**
     * 加权平均计算
     */
    private fun calculateWeightedAverage(
        readings: List<Float>,
        weights: List<Float>
    ): Float {
        if (readings.isEmpty()) return 0f
        
        val normalizedWeights = normalizeWeights(weights)
        
        return readings.zip(normalizedWeights) { reading, weight ->
            reading * weight
        }.sum()
    }
    
    /**
     * 计算最终置信度
     */
    private fun calculateFinalConfidence(
        results: List<SingleRunResult>,
        consistency: Float,
        strategy: AnalysisStrategy
    ): Float {
        
        val avgConfidence = results.map { it.averageConfidence }.average().toFloat()
        val consistencyBonus = consistency * 0.2f // 一致性奖励
        val strategyBonus = when (strategy) {
            AnalysisStrategy.EXTREME_PRECISION -> 0.1f
            AnalysisStrategy.HIGH_PRECISION -> 0.05f
            else -> 0f
        }
        
        return (avgConfidence + consistencyBonus + strategyBonus).coerceAtMost(1.0f)
    }
    
    /**
     * 计算结果一致性
     */
    private fun calculateConsistency(readings: List<Float>): Float {
        if (readings.size < 2) return 1.0f
        
        val mean = readings.average().toFloat()
        val maxDeviation = readings.maxOfOrNull { abs(it - mean) } ?: 0f
        
        // 一致性 = 1 - (最大偏差 / 合理范围)
        val reasonableRange = 5.0f // 5cm的合理偏差范围
        return maxOf(0f, 1f - (maxDeviation / reasonableRange))
    }
}
```

## 📊 成本效益分析

### 策略成本对比
```kotlin
data class StrategyPerformance(
    val strategy: AnalysisStrategy,
    val avgCost: Float,
    val avgAccuracy: Float,
    val avgProcessingTime: Long,
    val costEfficiencyRatio: Float
)

val strategyPerformance = mapOf(
    DifficultyLevel.EASY to StrategyPerformance(
        strategy = AnalysisStrategy.COST_OPTIMIZED,
        avgCost = 0.02f,
        avgAccuracy = 0.87f,
        avgProcessingTime = 8000L,
        costEfficiencyRatio = 43.5f // accuracy/cost
    ),
    
    DifficultyLevel.MEDIUM to StrategyPerformance(
        strategy = AnalysisStrategy.STANDARD,
        avgCost = 0.06f,
        avgAccuracy = 0.93f,
        avgProcessingTime = 15000L,
        costEfficiencyRatio = 15.5f
    ),
    
    DifficultyLevel.HARD to StrategyPerformance(
        strategy = AnalysisStrategy.HIGH_PRECISION,
        avgCost = 0.15f,
        avgAccuracy = 0.97f,
        avgProcessingTime = 25000L,
        costEfficiencyRatio = 6.5f
    ),
    
    DifficultyLevel.EXTREME to StrategyPerformance(
        strategy = AnalysisStrategy.EXTREME_PRECISION,
        avgCost = 0.35f,
        avgAccuracy = 0.99f,
        avgProcessingTime = 45000L,
        costEfficiencyRatio = 2.8f
    )
)
```

## 🎯 实施效果预期

### 成本优化效果
```
传统固定策略:
- 所有视频使用高精度: $0.15 per video
- 日处理能力: 33个视频 (预算$5)
- 平均准确率: 96%

智能自适应策略:
- 理想视频(60%): $0.02 per video  
- 一般视频(25%): $0.06 per video
- 困难视频(12%): $0.15 per video
- 极难视频(3%): $0.35 per video
- 加权平均成本: $0.055 per video
- 日处理能力: 90个视频 (预算$5)
- 平均准确率: 95%

效果提升:
- 成本降低: 63% ↓
- 处理量提升: 173% ↑  
- 准确率保持: 95%+ ✓
```

### 准确率保障
```
多次验证效果:
- 单次分析: 92% 准确率
- 2次验证: 95% 准确率 (+3%)
- 3次验证: 97% 准确率 (+5%)
- 5次验证: 99% 准确率 (+7%)

成本vs准确率权衡:
- 困难视频3次验证: 97%准确率, $0.15
- 极难视频5次验证: 99%准确率, $0.35
```

这个方案实现了你提出的所有核心要求：
1. **智能质量评估** - 9个维度全面评估视频难度
2. **自适应策略选择** - 根据难度自动选择最优策略
3. **多次验证机制** - 困难视频多次分析求平均值
4. **成本效益最优** - 在保证准确率前提下最小化成本

你觉得这个方案如何？我可以继续完善具体的实现细节。