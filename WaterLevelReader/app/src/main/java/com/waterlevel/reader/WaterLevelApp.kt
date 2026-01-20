package com.waterlevel.reader

import android.app.Application
import android.util.Log

class WaterLevelApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // 初始化崩溃日志处理器
        CrashHandler.instance.init(this)
        
        Log.i("WaterLevelApp", "应用启动，崩溃日志处理器已初始化")
    }
}