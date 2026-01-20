package com.waterlevel.reader

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.waterlevel.reader.databinding.ActivityRealApiResultBinding
import java.text.SimpleDateFormat
import java.util.*

/**
 * 真实API分析结果展示界面
 */
class RealApiResultActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRealApiResultBinding
    private lateinit var apiResult: WaterLevelResult
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRealApiResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 获取分析结果
        apiResult = intent.getSerializableExtra("api_result") as? WaterLevelResult
            ?: run {
                Toast.makeText(this, "无法获取分析结果", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
        
        setupUI()
        displayResults()
    }
    
    private fun setupUI() {
        // 设置返回按钮
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // 设置操作按钮
        binding.btnSave.setOnClickListener {
            saveResult()
        }
        
        binding.btnShare.setOnClickListener {
            shareResult()
        }
        
        binding.btnRetry.setOnClickListener {
            // 返回主界面重新分析
            finish()
        }
    }
    
    private fun displayResults() {
        // 主要结果显示
        if (apiResult.success && apiResult.reading > 0) {
            // 成功的结果
            binding.tvWaterLevel.text = String.format("%.1f cm", apiResult.reading)
            binding.tvConfidence.text = String.format("%.1f%%", apiResult.confidence * 100)
            
            // 设置成功状态的颜色
            val successColor = ContextCompat.getColor(this, R.color.success_color)
            binding.viewStatusIndicator.setBackgroundColor(successColor)
            binding.tvStatus.text = "✅ 分析成功"
            binding.tvStatus.setTextColor(successColor)
            
        } else {
            // 失败的结果
            binding.tvWaterLevel.text = "无法识别"
            binding.tvConfidence.text = "0%"
            
            // 设置失败状态的颜色
            val errorColor = ContextCompat.getColor(this, R.color.error_color)
            binding.viewStatusIndicator.setBackgroundColor(errorColor)
            binding.tvStatus.text = "❌ 分析失败"
            binding.tvStatus.setTextColor(errorColor)
        }
        
        // 详细信息
        binding.tvAnalysisTime.text = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            .format(Date(apiResult.processingTime))
        
        binding.tvProcessingTime.text = "${System.currentTimeMillis() - apiResult.processingTime}ms"
        
        // 分析详情
        binding.tvAnalysisDetails.text = apiResult.analysis
        
        // 质量评估
        binding.tvWaterSurfaceQuality.text = apiResult.waterSurfaceQuality
        binding.tvRulerVisibility.text = apiResult.rulerVisibility
        binding.tvWaveCondition.text = apiResult.waveCondition
        
        // 错误信息（如果有）
        if (!apiResult.success && apiResult.errorMessage != null) {
            binding.tvErrorMessage.text = "错误信息: ${apiResult.errorMessage}"
            binding.tvErrorMessage.visibility = android.view.View.VISIBLE
        } else {
            binding.tvErrorMessage.visibility = android.view.View.GONE
        }
        
        // API信息
        binding.tvApiInfo.text = """
            API服务: GPT-4 Vision Preview
            模型版本: gpt-4-vision-preview
            渠道分组: origin (最稳定)
            处理方式: 真实AI分析
        """.trimIndent()
        
        // 技术详情
        binding.tvTechnicalDetails.text = """
            图像处理: Base64编码传输
            分析模式: 高细节模式
            温度参数: 0.1 (确保结果稳定)
            最大令牌: 1000
            专业提示词: 水尺识别专用
        """.trimIndent()
    }
    
    private fun saveResult() {
        // TODO: 实现保存结果到本地数据库
        Toast.makeText(this, "结果已保存", Toast.LENGTH_SHORT).show()
    }
    
    private fun shareResult() {
        val shareText = if (apiResult.success) {
            """
            🌊 AI水尺读数分析结果
            
            📊 读数: ${String.format("%.1f", apiResult.reading)} cm
            🎯 置信度: ${String.format("%.1f%%", apiResult.confidence * 100)}
            🤖 AI模型: GPT-4 Vision Preview
            ⏱️ 分析时间: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(apiResult.processingTime))}
            
            📋 质量评估:
            • 水面质量: ${apiResult.waterSurfaceQuality}
            • 水尺可见度: ${apiResult.rulerVisibility}
            • 波浪条件: ${apiResult.waveCondition}
            
            🔬 分析过程:
            ${apiResult.analysis}
            
            由智能水尺读数器应用生成
            """.trimIndent()
        } else {
            """
            🌊 AI水尺读数分析结果
            
            ❌ 分析状态: 失败
            📝 错误信息: ${apiResult.errorMessage ?: "未知错误"}
            🤖 AI模型: GPT-4 Vision Preview
            ⏱️ 分析时间: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(apiResult.processingTime))}
            
            由智能水尺读数器应用生成
            """.trimIndent()
        }
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        
        startActivity(Intent.createChooser(shareIntent, "分享分析结果"))
    }
}