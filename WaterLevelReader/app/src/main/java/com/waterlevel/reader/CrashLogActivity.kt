package com.waterlevel.reader

import android.os.Bundle
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class CrashLogActivity : AppCompatActivity() {
    
    private lateinit var tvLogs: TextView
    private lateinit var btnRefresh: Button
    private lateinit var btnClear: Button
    private lateinit var btnBack: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 动态创建布局
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        
        // 标题
        val title = TextView(this).apply {
            text = "崩溃日志"
            textSize = 20f
            setPadding(0, 0, 0, 16)
        }
        layout.addView(title)
        
        // 按钮容器
        val buttonLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
        }
        
        btnRefresh = Button(this).apply {
            text = "刷新"
            setOnClickListener { loadLogs() }
        }
        buttonLayout.addView(btnRefresh)
        
        btnClear = Button(this).apply {
            text = "清空日志"
            setOnClickListener { clearLogs() }
        }
        buttonLayout.addView(btnClear)
        
        btnBack = Button(this).apply {
            text = "返回"
            setOnClickListener { finish() }
        }
        buttonLayout.addView(btnBack)
        
        layout.addView(buttonLayout)
        
        // 日志显示区域
        val scrollView = ScrollView(this).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT
            )
        }
        
        tvLogs = TextView(this).apply {
            textSize = 12f
            setTextIsSelectable(true)
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFF5F5F5.toInt())
        }
        scrollView.addView(tvLogs)
        layout.addView(scrollView)
        
        setContentView(layout)
        
        // 加载日志
        loadLogs()
    }
    
    private fun loadLogs() {
        val logs = CrashHandler.instance.getCrashLogs(this)
        
        if (logs.isEmpty()) {
            tvLogs.text = "暂无崩溃日志\n\n这是好消息！说明应用运行正常。"
            return
        }
        
        val sb = StringBuilder()
        sb.append("共找到 ${logs.size} 个崩溃日志\n")
        sb.append("=" * 60).append("\n\n")
        
        logs.forEachIndexed { index, file ->
            sb.append("【日志 ${index + 1}】\n")
            sb.append("文件: ${file.name}\n")
            sb.append("大小: ${file.length()} 字节\n")
            sb.append("时间: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(file.lastModified())}\n")
            sb.append("\n")
            
            // 读取日志内容
            try {
                val content = file.readText()
                sb.append(content)
            } catch (e: Exception) {
                sb.append("读取失败: ${e.message}")
            }
            
            sb.append("\n").append("=" * 60).append("\n\n")
        }
        
        tvLogs.text = sb.toString()
    }
    
    private fun clearLogs() {
        AlertDialog.Builder(this)
            .setTitle("确认清空")
            .setMessage("确定要清空所有崩溃日志吗？")
            .setPositiveButton("确定") { _, _ ->
                val logs = CrashHandler.instance.getCrashLogs(this)
                logs.forEach { it.delete() }
                Toast.makeText(this, "已清空 ${logs.size} 个日志", Toast.LENGTH_SHORT).show()
                loadLogs()
            }
            .setNegativeButton("取消", null)
            .show()
    }
}

private operator fun String.times(n: Int): String = this.repeat(n)