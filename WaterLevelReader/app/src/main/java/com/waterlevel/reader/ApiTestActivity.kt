package com.waterlevel.reader

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ApiTestActivity : AppCompatActivity() {
    
    private lateinit var tvStatus: TextView
    private lateinit var tvResult: TextView
    private lateinit var btnTest: Button
    private lateinit var btnBack: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_api_test)
        
        initViews()
        setupListeners()
    }
    
    private fun initViews() {
        tvStatus = findViewById(R.id.tv_status)
        tvResult = findViewById(R.id.tv_result)
        btnTest = findViewById(R.id.btn_test)
        btnBack = findViewById(R.id.btn_back)
    }
    
    private fun setupListeners() {
        btnTest.setOnClickListener {
            testApiConnection()
        }
        
        btnBack.setOnClickListener {
            finish()
        }
    }
    
    private fun testApiConnection() {
        tvStatus.text = "正在测试API连接..."
        tvResult.text = "请稍候..."
        btnTest.isEnabled = false
        
        lifecycleScope.launch {
            try {
                val tester = ApiConnectionTester()
                val (success, message) = tester.testConnectionWithDetails()
                
                tvStatus.text = "测试完成"
                tvResult.text = if (success) {
                    "✅ API连接成功\n\n$message"
                } else {
                    "❌ API连接失败\n\n$message"
                }
            } catch (e: Exception) {
                tvStatus.text = "测试失败"
                tvResult.text = "❌ 发生错误\n\n错误类型: ${e.javaClass.simpleName}\n错误信息: ${e.message}\n\n${e.stackTraceToString().take(500)}"
            } finally {
                btnTest.isEnabled = true
            }
        }
    }
}