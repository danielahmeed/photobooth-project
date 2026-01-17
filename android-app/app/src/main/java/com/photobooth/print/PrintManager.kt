package com.photobooth.print

import android.bluetooth.BluetoothDevice
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.photobooth.bluetooth.BluetoothManager
import com.photobooth.image.ImageProcessor

class PrintManager(context: Context) {
    private val bluetoothManager = BluetoothManager(context)
    private val imageProcessor = ImageProcessor()
    private var isConnected = false
    
    /**
     * Start discovering Bluetooth printers
     */
    fun startDiscovery(callback: (Set<BluetoothDevice>) -> Unit) {
        if (!bluetoothManager.isBluetoothSupported()) {
            Log.e(TAG, "Bluetooth not supported")
            return
        }
        
        if (!bluetoothManager.isBluetoothEnabled()) {
            Log.e(TAG, "Bluetooth not enabled")
            return
        }
        
        bluetoothManager.startDiscovery(callback)
    }
    
    /**
     * Stop discovering Bluetooth devices
     */
    fun stopDiscovery() {
        bluetoothManager.stopDiscovery()
    }
    
    /**
     * Connect to a Bluetooth printer
     */
    fun connectToPrinter(device: BluetoothDevice, callback: (Boolean) -> Unit) {
        bluetoothManager.connectToDevice(device) { success ->
            isConnected = success
            callback(success)
        }
    }
    
    /**
     * Print an image
     */
    fun printImage(bitmap: Bitmap, printerWidth: Int = 384, callback: (Boolean, String) -> Unit) {
        if (!isConnected) {
            callback(false, "Not connected to printer")
            return
        }
        
        try {
            // Process image for printing
            var processedBitmap = bitmap
            
            // 1. Convert to grayscale
            processedBitmap = imageProcessor.convertToGrayscale(processedBitmap)
            
            // 2. Resize to printer width
            processedBitmap = imageProcessor.resizeBitmap(processedBitmap, printerWidth)
            
            // 3. Apply dithering for better print quality
            processedBitmap = imageProcessor.applyDithering(processedBitmap)
            
            // 4. Convert to ESC/POS format
            val escposData = imageProcessor.convertToESCPOS(processedBitmap)
            
            // 5. Send to printer
            bluetoothManager.sendPrintData(escposData) { success ->
                if (success) {
                    callback(true, "Print successful")
                } else {
                    callback(false, "Failed to send print data")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing image for printing", e)
            callback(false, "Error processing image: ${e.message}")
        }
    }
    
    /**
     * Disconnect from printer
     */
    fun disconnect() {
        bluetoothManager.disconnect()
        isConnected = false
    }
    
    /**
     * Cleanup resources
     */
    fun cleanup() {
        bluetoothManager.cleanup()
        isConnected = false
    }
    
    /**
     * Check if connected to a printer
     */
    fun isConnected(): Boolean {
        return isConnected
    }
    
    companion object {
        private const val TAG = "PrintManager"
    }
}