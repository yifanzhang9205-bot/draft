package com.waterlevel.reader

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

class MainActivity : AppCompatActivity() {
    
    private var videoUri: Uri? = null
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            startVideoCapture()
        } else {
            // 显示权限说明
            AlertDialog.Builder(this)
                .setTitle("需要权限")
                .setMessage("应用需要相机和存储权限才能拍摄视频。请在设置中授予权限。")
                .setPositiveButton("确定") { _, _ -> }
                .show()
        }
    }
    
    private val videoCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            videoUri?.let { uri ->
                // 启动视频分析
                val intent = Intent(this, VideoAnalysisActivity::class.java)
                intent.putExtra("video_uri", uri.toString())
                startActivity(intent)
            }
        } else {
            Toast.makeText(this, "视频拍摄已取消", Toast.LENGTH_SHORT).show()
        }
    }
    
    // 添加视频选择器
    private val videoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // 启动视频分析
            val intent = Intent(this, VideoAnalysisActivity::class.java)
            intent.putExtra("video_uri", it.toString())
            startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        val captureButton = findViewById<Button>(R.id.btn_capture_video)
        val uploadButton = findViewById<Button>(R.id.btn_upload_video)
        val testApiButton = findViewById<Button>(R.id.btn_test_api)
        val viewLogsButton = findViewById<Button>(R.id.btn_view_logs)
        
        captureButton.setOnClickListener {
            checkPermissionsAndCapture()
        }
        
        uploadButton.setOnClickListener {
            selectVideo()
        }
        
        testApiButton.setOnClickListener {
            val intent = Intent(this, ApiTestActivity::class.java)
            startActivity(intent)
        }
        
        viewLogsButton.setOnClickListener {
            val intent = Intent(this, CrashLogActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun selectVideo() {
        Toast.makeText(this, "请选择视频文件", Toast.LENGTH_SHORT).show()
        videoPickerLauncher.launch("video/*")
    }
    
    private fun checkPermissionsAndCapture() {
        // 根据Android版本请求不同的权限
        val permissions = mutableListOf(
            Manifest.permission.CAMERA
        )
        
        // Android 13以下需要存储权限
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        
        // 录音权限（可选）
        permissions.add(Manifest.permission.RECORD_AUDIO)
        
        val needPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (needPermissions.isEmpty()) {
            Toast.makeText(this, "权限已授予，启动相机...", Toast.LENGTH_SHORT).show()
            startVideoCapture()
        } else {
            Toast.makeText(this, "需要授予 ${needPermissions.size} 个权限", Toast.LENGTH_SHORT).show()
            requestPermissionLauncher.launch(needPermissions.toTypedArray())
        }
    }
    
    private fun startVideoCapture() {
        try {
            Toast.makeText(this, "正在启动相机...", Toast.LENGTH_SHORT).show()
            
            // 创建视频文件
            val videoFile = File(getExternalFilesDir(null), "water_level_${System.currentTimeMillis()}.mp4")
            Toast.makeText(this, "视频文件: ${videoFile.name}", Toast.LENGTH_SHORT).show()
            
            videoUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", videoFile)
            
            // 启动相机
            val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE).apply {
                putExtra(MediaStore.EXTRA_OUTPUT, videoUri)
                putExtra(MediaStore.EXTRA_DURATION_LIMIT, 30) // 30秒限制
                putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1) // 高质量
            }
            
            // 检查是否有相机应用
            if (intent.resolveActivity(packageManager) != null) {
                Toast.makeText(this, "找到相机应用，正在启动...", Toast.LENGTH_SHORT).show()
                videoCaptureLauncher.launch(intent)
            } else {
                Toast.makeText(this, "未找到相机应用！", Toast.LENGTH_LONG).show()
                AlertDialog.Builder(this)
                    .setTitle("错误")
                    .setMessage("您的设备没有相机应用，无法拍摄视频。")
                    .setPositiveButton("确定", null)
                    .show()
            }
        } catch (e: Exception) {
            val errorMsg = "启动相机失败: ${e.message}"
            Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            AlertDialog.Builder(this)
                .setTitle("错误")
                .setMessage(errorMsg + "\n\n" + e.stackTraceToString())
                .setPositiveButton("确定", null)
                .show()
            e.printStackTrace()
        }
    }
}