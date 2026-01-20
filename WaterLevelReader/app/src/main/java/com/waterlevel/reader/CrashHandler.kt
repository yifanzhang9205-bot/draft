package com.waterlevel.reader

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * 崩溃日志处理器
 * 自动捕获并保存应用崩溃信息
 */
class CrashHandler private constructor() : Thread.UncaughtExceptionHandler {
    
    private var context: Context? = null
    private var defaultHandler: Thread.UncaughtExceptionHandler? = null
    
    companion object {
        private const val TAG = "CrashHandler"
        private const val LOG_DIR = "crash_logs"
        
        val instance: CrashHandler by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
            CrashHandler()
        }
    }
    
    fun init(context: Context) {
        this.context = context.applicationContext
        defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler(this)
    }
    
    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        try {
            // 保存崩溃日志
            saveCrashLog(throwable)
            
            // 显示友好提示
            showCrashDialog(throwable)
            
        } catch (e: Exception) {
            Log.e(TAG, "保存崩溃日志失败", e)
        } finally {
            // 调用系统默认的异常处理
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
    
    private fun saveCrashLog(throwable: Throwable) {
        val ctx = context ?: return
        
        try {
            // 创建日志目录
            val logDir = File(ctx.getExternalFilesDir(null), LOG_DIR)
            if (!logDir.exists()) {
                logDir.mkdirs()
            }
            
            // 生成日志文件名
            val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
                .format(Date())
            val logFile = File(logDir, "crash_$timestamp.txt")
            
            // 写入日志内容
            logFile.writeText(buildCrashLog(throwable))
            
            Log.i(TAG, "崩溃日志已保存: ${logFile.absolutePath}")
            
        } catch (e: Exception) {
            Log.e(TAG, "写入崩溃日志失败", e)
        }
    }
    
    private fun buildCrashLog(throwable: Throwable): String {
        val sb = StringBuilder()
        
        // 时间戳
        sb.append("崩溃时间: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\n")
        sb.append("=" * 60).append("\n\n")
        
        // 设备信息
        sb.append("【设备信息】\n")
        sb.append("品牌: ${Build.BRAND}\n")
        sb.append("型号: ${Build.MODEL}\n")
        sb.append("Android版本: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
        sb.append("制造商: ${Build.MANUFACTURER}\n")
        sb.append("\n")
        
        // 应用信息
        context?.let { ctx ->
            try {
                val packageInfo = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
                sb.append("【应用信息】\n")
                sb.append("包名: ${ctx.packageName}\n")
                sb.append("版本: ${packageInfo.versionName} (${packageInfo.versionCode})\n")
                sb.append("\n")
            } catch (e: Exception) {
                // 忽略
            }
        }
        
        // 异常信息
        sb.append("【异常信息】\n")
        sb.append("异常类型: ${throwable.javaClass.name}\n")
        sb.append("异常消息: ${throwable.message}\n")
        sb.append("\n")
        
        // 堆栈跟踪
        sb.append("【堆栈跟踪】\n")
        val sw = StringWriter()
        val pw = PrintWriter(sw)
        throwable.printStackTrace(pw)
        sb.append(sw.toString())
        
        return sb.toString()
    }
    
    private fun showCrashDialog(throwable: Throwable) {
        // 这里可以显示一个友好的崩溃提示对话框
        // 但需要在UI线程中执行，这里简化处理
        Log.e(TAG, "应用崩溃: ${throwable.message}", throwable)
    }
    
    /**
     * 获取所有崩溃日志文件
     */
    fun getCrashLogs(context: Context): List<File> {
        val logDir = File(context.getExternalFilesDir(null), LOG_DIR)
        if (!logDir.exists()) {
            return emptyList()
        }
        
        return logDir.listFiles()?.filter { it.name.startsWith("crash_") && it.name.endsWith(".txt") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }
    
    /**
     * 清理旧的崩溃日志（保留最近10个）
     */
    fun cleanOldLogs(context: Context) {
        val logs = getCrashLogs(context)
        if (logs.size > 10) {
            logs.drop(10).forEach { it.delete() }
        }
    }
}

private operator fun String.times(n: Int): String = this.repeat(n)