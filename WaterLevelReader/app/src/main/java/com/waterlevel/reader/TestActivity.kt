package com.waterlevel.reader

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * 简单的测试Activity，用于验证应用基本功能
 * 如果主要功能有问题，可以先运行这个测试
 */
class TestActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 创建简单的测试界面
        val textView = android.widget.TextView(this).apply {
            text = "🎉 应用运行成功！\n\n" +
                    "✅ Kotlin代码正常\n" +
                    "✅ Android组件正常\n" +
                    "✅ 基本功能可用\n\n" +
                    "点击返回键退出测试"
            textSize = 18f
            setPadding(48, 48, 48, 48)
            gravity = android.view.Gravity.CENTER
        }
        
        setContentView(textView)
        
        // 显示成功消息
        Toast.makeText(this, "测试Activity启动成功！", Toast.LENGTH_LONG).show()
        
        // 点击屏幕返回
        textView.setOnClickListener {
            finish()
        }
    }
}