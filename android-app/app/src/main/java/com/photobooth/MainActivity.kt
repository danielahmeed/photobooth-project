package com.photobooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.photobooth.ui.theme.PhotoBoothTheme

class MainActivity : ComponentActivity() {
    
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        BluetoothAdapter.getDefaultAdapter()
    }
    
    // Permission request launcher
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.CAMERA, false) -> {
                // Camera permission granted
                initializeCamera()
            }
            permissions.getOrDefault(Manifest.permission.BLUETOOTH_CONNECT, false) -> {
                // Bluetooth permission granted
                initializeBluetooth()
            }
            else -> {
                // Permissions denied
                Toast.makeText(
                    this,
                    "Permissions are required for this app to function properly",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check and request permissions
        when {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Permissions already granted
                initializeCamera()
                initializeBluetooth()
            }
            else -> {
                // Request permissions
                requestPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.CAMERA,
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN
                    )
                )
            }
        }
        
        setContent {
            PhotoBoothTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Main app content would go here
                    // For now, we'll just show a simple message
                    androidx.compose.material3.Text(
                        text = "Photo Booth App",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }
    }
    
    private fun initializeCamera() {
        // Initialize camera functionality
        // This would typically involve setting up CameraX
    }
    
    private fun initializeBluetooth() {
        // Check if Bluetooth is supported
        if (bluetoothAdapter == null) {
            Toast.makeText(
                this,
                "Bluetooth is not supported on this device",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        
        // Enable Bluetooth if it's not already enabled
        if (!bluetoothAdapter!!.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            // In a real implementation, you would use an ActivityResultLauncher
            // For simplicity, we're just showing a message here
            Toast.makeText(
                this,
                "Please enable Bluetooth in settings",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}