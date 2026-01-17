package com.photobooth.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.File

class ImageProcessor {
    
    /**
     * Convert a color image to grayscale
     */
    fun convertToGrayscale(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        val grayscaleBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(grayscaleBitmap)
        val paint = Paint()
        
        // Create a color matrix for grayscale conversion
        val matrix = floatArrayOf(
            0.3f, 0.59f, 0.11f, 0f, 0f,
            0.3f, 0.59f, 0.11f, 0f, 0f,
            0.3f, 0.59f, 0.11f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        
        val colorMatrix = android.graphics.ColorMatrix(matrix)
        paint.colorMatrix = colorMatrix
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        
        return grayscaleBitmap
    }
    
    /**
     * Resize bitmap to specified width while maintaining aspect ratio
     */
    fun resizeBitmap(bitmap: Bitmap, targetWidth: Int): Bitmap {
        val aspectRatio = bitmap.width.toDouble() / bitmap.height.toDouble()
        val targetHeight = (targetWidth / aspectRatio).toInt()
        
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }
    
    /**
     * Apply contrast adjustment to bitmap
     */
    fun adjustContrast(bitmap: Bitmap, contrast: Float): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        val contrastBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(contrastBitmap)
        val paint = Paint()
        
        val matrix = android.graphics.ColorMatrix().apply {
            setScale(contrast, contrast, contrast, 1f)
        }
        
        paint.colorMatrix = matrix
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        
        return contrastBitmap
    }
    
    /**
     * Apply simple thresholding for binary conversion
     */
    fun applyThreshold(bitmap: Bitmap, threshold: Int = 128): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        val thresholdBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        
        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixel = bitmap.getPixel(x, y)
                val gray = (Color.red(pixel) + Color.green(pixel) + Color.blue(pixel)) / 3
                val binary = if (gray > threshold) Color.WHITE else Color.BLACK
                thresholdBitmap.setPixel(x, y, binary)
            }
        }
        
        return thresholdBitmap
    }
    
    /**
     * Apply Floyd-Steinberg dithering for better B/W representation
     */
    fun applyDithering(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        // Convert to grayscale first if needed
        val grayBitmap = if (bitmap.config != Bitmap.Config.ALPHA_8) {
            convertToGrayscale(bitmap)
        } else {
            bitmap
        }
        
        val ditheredBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(width * height)
        grayBitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        
        // Convert to grayscale values (0-255)
        val grayscale = pixels.map { Color.red(it).toFloat() }.toMutableList()
        
        for (y in 0 until height) {
            for (x in 0 until width) {
                val index = y * width + x
                val oldPixel = grayscale[index]
                val newPixel = if (oldPixel > 128) 255f else 0f
                grayscale[index] = newPixel
                val quantError = oldPixel - newPixel
                
                // Distribute error to neighboring pixels
                if (x + 1 < width) {
                    grayscale[index + 1] += quantError * (7f / 16f)
                }
                if (y + 1 < height) {
                    if (x - 1 >= 0) {
                        grayscale[index + width - 1] += quantError * (3f / 16f)
                    }
                    grayscale[index + width] += quantError * (5f / 16f)
                    if (x + 1 < width) {
                        grayscale[index + width + 1] += quantError * (1f / 16f)
                    }
                }
            }
        }
        
        // Convert back to bitmap
        for (i in pixels.indices) {
            pixels[i] = if (grayscale[i] > 128) Color.WHITE else Color.BLACK
        }
        
        ditheredBitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        
        return ditheredBitmap
    }
    
    /**
     * Convert bitmap to ESC/POS format for thermal printer
     */
    fun convertToESCPOS(bitmap: Bitmap): ByteArray {
        val width = bitmap.width
        val height = bitmap.height
        
        // ESC/POS command for bit image
        val header = byteArrayOf(
            0x1B.toByte(), 0x2A.toByte(),  // GS * - bit image
            0x21.toByte(),  // Format 33 (24-dot density)
            (width % 256).toByte(),  // Width low byte
            (width / 256).toByte()   // Width high byte
        )
        
        val outputStream = ByteArrayOutputStream()
        outputStream.write(header)
        
        // Convert bitmap to printer format
        for (y in 0 until height step 24) {
            val lineHeight = minOf(24, height - y)
            
            for (x in 0 until width) {
                var columnData = 0
                for (k in 0 until lineHeight) {
                    val pixel = bitmap.getPixel(x, y + k)
                    val isBlack = Color.red(pixel) < 128
                    if (isBlack) {
                        columnData = columnData or (1 shl (lineHeight - 1 - k))
                    }
                }
                outputStream.write(columnData)
            }
            
            // Line feed
            outputStream.write(0x0A)
        }
        
        // Cut paper command
        outputStream.write(byteArrayOf(0x1D, 0x56, 0x41, 0x03))
        
        return outputStream.toByteArray()
    }
    
    /**
     * Load bitmap from file
     */
    fun loadBitmapFromFile(file: File): Bitmap? {
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            Log.e(TAG, "Error loading bitmap from file", e)
            null
        }
    }
    
    companion object {
        private const val TAG = "ImageProcessor"
    }
}