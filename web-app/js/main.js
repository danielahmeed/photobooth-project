// DOM Elements
const cameraPreview = document.getElementById('camera-preview');
const captureCanvas = document.getElementById('capture-canvas');
const previewImage = document.getElementById('preview-image');
const captureBtn = document.getElementById('capture-btn');
const retakeBtn = document.getElementById('retake-btn');
const printBtn = document.getElementById('print-btn');
const connectPrinterBtn = document.getElementById('connect-printer');
const printerStatus = document.getElementById('printer-status');
const connectionStatus = document.getElementById('connection-status');

// State variables
let stream = null;
let capturedImage = null;
let printerDevice = null;

// Initialize the app
document.addEventListener('DOMContentLoaded', async () => {
    try {
        await initializeCamera();
        updateUIState('camera');
    } catch (error) {
        console.error('Error initializing camera:', error);
        alert('Failed to access camera. Please check permissions.');
    }
});

// Initialize camera
async function initializeCamera() {
    try {
        stream = await navigator.mediaDevices.getUserMedia({ 
            video: { 
                facingMode: 'environment',
                width: { ideal: 1280 },
                height: { ideal: 720 }
            }, 
            audio: false 
        });
        
        cameraPreview.srcObject = stream;
    } catch (error) {
        console.error('Error accessing camera:', error);
        throw error;
    }
}

// Capture photo
captureBtn.addEventListener('click', () => {
    const context = captureCanvas.getContext('2d');
    
    // Set canvas dimensions to match video
    captureCanvas.width = cameraPreview.videoWidth;
    captureCanvas.height = cameraPreview.videoHeight;
    
    // Draw current video frame to canvas
    context.drawImage(cameraPreview, 0, 0);
    
    // Convert to image data
    capturedImage = captureCanvas.toDataURL('image/png');
    
    // Show preview
    previewImage.src = capturedImage;
    updateUIState('preview');
});

// Retake photo
retakeBtn.addEventListener('click', () => {
    updateUIState('camera');
});

// Print photo
printBtn.addEventListener('click', async () => {
    if (!printerDevice) {
        alert('Please connect to a printer first.');
        return;
    }
    
    try {
        updateUIState('printing');
        await printImage(capturedImage);
        updateUIState('printComplete');
    } catch (error) {
        console.error('Error printing:', error);
        alert('Failed to print. Please try again.');
        updateUIState('preview');
    }
});

// Connect to printer
connectPrinterBtn.addEventListener('click', async () => {
    try {
        // Check if Web Bluetooth is supported
        if (!navigator.bluetooth) {
            alert('Web Bluetooth is not supported in your browser. Please use Chrome on Android.');
            return;
        }
        
        // Request Bluetooth device
        printerDevice = await navigator.bluetooth.requestDevice({
            filters: [
                { services: ['generic_access'] }
            ],
            optionalServices: ['000018f0-0000-1000-8000-00805f9b34fb'] // Example service
        });
        
        // Update UI
        printerStatus.textContent = `Printer: ${printerDevice.name}`;
        connectionStatus.classList.add('connected');
        connectPrinterBtn.textContent = 'Printer Connected';
        connectPrinterBtn.disabled = true;
        
        console.log('Connected to printer:', printerDevice.name);
    } catch (error) {
        console.error('Error connecting to printer:', error);
        alert('Failed to connect to printer. Please try again.');
    }
});

// Print image function (placeholder)
async function printImage(imageData) {
    // This is a placeholder implementation
    // In a real implementation, you would:
    // 1. Convert image to grayscale
    // 2. Resize to printer width
    // 3. Apply dithering
    // 4. Convert to ESC/POS commands
    // 5. Send to printer via Bluetooth
    
    return new Promise((resolve) => {
        // Simulate printing process
        let progress = 0;
        const progressFill = document.querySelector('.progress-fill');
        
        const interval = setInterval(() => {
            progress += 10;
            progressFill.style.width = `${progress}%`;
            
            if (progress >= 100) {
                clearInterval(interval);
                setTimeout(resolve, 500);
            }
        }, 200);
    });
}

// Update UI state
function updateUIState(state) {
    // Hide all states
    document.querySelector('.camera-container').style.display = 'none';
    document.querySelector('.preview-container').style.display = 'none';
    document.querySelector('.print-progress').style.display = 'none';
    document.querySelector('.controls').style.display = 'none';
    
    switch (state) {
        case 'camera':
            document.querySelector('.camera-container').style.display = 'flex';
            document.querySelector('.controls').style.display = 'flex';
            captureBtn.style.display = 'flex';
            retakeBtn.style.display = 'none';
            printBtn.style.display = 'none';
            break;
            
        case 'preview':
            document.querySelector('.preview-container').style.display = 'flex';
            document.querySelector('.controls').style.display = 'flex';
            captureBtn.style.display = 'none';
            retakeBtn.style.display = 'block';
            printBtn.style.display = 'block';
            break;
            
        case 'printing':
            document.querySelector('.print-progress').style.display = 'flex';
            break;
            
        case 'printComplete':
            alert('Photo printed successfully!');
            updateUIState('camera');
            break;
    }
}

// Clean up on unload
window.addEventListener('beforeunload', () => {
    if (stream) {
        stream.getTracks().forEach(track => track.stop());
    }
});