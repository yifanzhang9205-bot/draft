package com.waterlevel.reader

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class CommercialResultActivity : AppCompatActivity() {
    
    private lateinit var tvResult: TextView
    private lateinit var tvEnvironment: TextView
    private lateinit var tvCost: TextView
    private lateinit var tvConfidence: TextView
    private lateinit var btnBack: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_commercial_result)
        
        initViews()
        setupListeners()
        analyzeVideo()
    }
    
    private fun initViews() {
        tvResult = findViewById(R.id.tv_result)
        tvEnvironment = findViewById(R.id.tv_environment)
        tvCost = findViewById(R.id.tv_cost)
        tvConfidence = findViewById(R.id.tv_confidence)
        btnBack = findViewById(R.id.btn_back)
    }
    
    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }
    }
    
    private fun analyzeVideo() {
        val uriString = intent.getStringExtra("video_uri")
        val videoUri = Uri.parse(uriString)
        
        lifecycleScope.launch {
            val commercialEngine = CommercialEngine(this@CommercialResultActivity)
            val result = commercialEngine.analyzeVideo(videoUri)
            
            displayResult(result)
        }
    }
    
    private fun displayResult(result: CommercialAnalysisResult) {
        tvResult.text = "水位读数: ${String.format("%.2f", result.waterLevel)} cm"
        tvEnvironment.text = "环境条件: ${result.environment}"
        tvCost.text = "分析费用: $${String.format("%.2f", result.cost)}"
        tvConfidence.text = "置信度: ${String.format("%.1f", result.confidence * 100)}%"
    }
}