package com.waterlevel.reader

import android.content.Context
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

class WaterLevelDetector(private val context: Context) {
    
    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    
    suspend fun detectWaterLevel(bitmap: Bitmap): Float? {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val result = textRecognizer.process(image).await()
            
            // 简化的文字识别逻辑
            val numbers = result.text.split("\\s+".toRegex())
                .mapNotNull { it.toFloatOrNull() }
                .filter { it > 0 && it < 1000 } // 合理的水位范围
            
            numbers.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }
    
    fun cleanup() {
        textRecognizer.close()
    }
}