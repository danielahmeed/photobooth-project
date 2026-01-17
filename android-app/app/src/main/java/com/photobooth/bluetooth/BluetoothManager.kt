package com.photobooth.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

class BluetoothManager(private val context: Context) {
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    
    // For discovering devices
    private val discoveredDevices = mutableSetOf<BluetoothDevice>()
    private var discoveryCallback: ((Set<BluetoothDevice>) -> Unit)? = null
    
    // BroadcastReceiver for device discovery
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? =
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    device?.let {
                        if (it.name != null) {
                            discoveredDevices.add(it)
                            discoveryCallback?.invoke(discoveredDevices)
                        }
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    discoveryCallback?.invoke(discoveredDevices)
                }
            }
        }
    }
    
    init {
        // Register receiver for device discovery
        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        context.registerReceiver(receiver, filter)
    }
    
    fun isBluetoothSupported(): Boolean {
        return bluetoothAdapter != null
    }
    
    fun isBluetoothEnabled(): Boolean {
        return bluetoothAdapter?.isEnabled == true
    }
    
    fun startDiscovery(callback: (Set<BluetoothDevice>) -> Unit) {
        if (!isBluetoothEnabled()) return
        
        discoveryCallback = callback
        discoveredDevices.clear()
        
        if (bluetoothAdapter?.isDiscovering == true) {
            bluetoothAdapter.cancelDiscovery()
        }
        
        bluetoothAdapter?.startDiscovery()
    }
    
    fun stopDiscovery() {
        bluetoothAdapter?.cancelDiscovery()
    }
    
    fun connectToDevice(device: BluetoothDevice, onConnected: (Boolean) -> Unit) {
        Thread {
            try {
                // Standard SerialPortService ID for SPP
                val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
                bluetoothSocket = device.createRfcommSocketToServiceRecord(uuid)
                
                // Cancel discovery to prevent slowdown
                bluetoothAdapter?.cancelDiscovery()
                
                // Connect to the device
                bluetoothSocket?.connect()
                
                // Get output stream
                outputStream = bluetoothSocket?.outputStream
                
                // Notify success
                (context.mainExecutor).execute {
                    onConnected(true)
                }
            } catch (e: IOException) {
                Log.e(TAG, "Connection failed", e)
                disconnect()
                
                // Notify failure
                (context.mainExecutor).execute {
                    onConnected(false)
                }
            }
        }.start()
    }
    
    fun sendPrintData(data: ByteArray, callback: (Boolean) -> Unit) {
        Thread {
            try {
                outputStream?.write(data)
                outputStream?.flush()
                
                // Notify success
                (context.mainExecutor).execute {
                    callback(true)
                }
            } catch (e: IOException) {
                Log.e(TAG, "Failed to send data", e)
                
                // Notify failure
                (context.mainExecutor).execute {
                    callback(false)
                }
            }
        }.start()
    }
    
    fun disconnect() {
        try {
            outputStream?.close()
            bluetoothSocket?.close()
        } catch (e: IOException) {
            Log.e(TAG, "Error closing connection", e)
        } finally {
            outputStream = null
            bluetoothSocket = null
        }
    }
    
    fun cleanup() {
        try {
            context.unregisterReceiver(receiver)
        } catch (e: IllegalArgumentException) {
            // Receiver was not registered
            Log.w(TAG, "Receiver not registered", e)
        }
        stopDiscovery()
        disconnect()
    }
    
    companion object {
        private const val TAG = "BluetoothManager"
    }
}