# Photo Booth System - Architecture Design

## Overview

The Photo Booth System is designed as a dual-platform solution with an Android native app and a Progressive Web App (PWA) that can capture photos and print them on Bluetooth-enabled thermal printers. The system follows a modular architecture to ensure maintainability and scalability.

## System Architecture

### High-Level Components

1. **User Interface Layer**
   - Provides the user experience for capturing, previewing, and printing photos
   - Implemented differently for Android and Web platforms but with similar workflows

2. **Camera Module**
   - Handles camera access, preview, and image capture
   - Uses platform-specific APIs (CameraX for Android, getUserMedia for Web)

3. **Image Processing Module**
   - Converts color images to black and white
   - Resizes images to printer specifications
   - Applies dithering and contrast enhancements
   - Encodes images into printer command format

4. **Bluetooth Communication Module**
   - Manages device discovery, pairing, and connections
   - Handles data transmission to the printer
   - Implements error handling and reconnection logic

5. **Printer Adapter Layer**
   - Translates processed images into printer-specific command sequences
   - Supports ESC/POS protocol for thermal printers

6. **Data Management Module** (Optional)
   - Handles local storage of images and logs
   - Manages user preferences and printer settings

## Android App Architecture (MVVM)

### Layers

1. **Presentation Layer**
   - **View**: UI components built with Jetpack Compose or XML layouts
   - **ViewModel**: Manages UI-related data and handles user interactions
   - **Navigation**: Manages app navigation between different screens

2. **Domain Layer**
   - **Use Cases**: Encapsulates business logic for camera, image processing, and printing
   - **Repositories**: Abstract data sources and provide clean APIs to the presentation layer

3. **Data Layer**
   - **Data Sources**: 
     - Camera repository (CameraX integration)
     - Bluetooth repository (Android Bluetooth APIs)
     - Local storage (Room database for optional features)
   - **Models**: Data classes representing images, printer settings, and app state

### Key Components

#### Camera Module
```
CameraManager
├── CameraPreviewController
├── ImageCaptureController
├── CameraSettingsManager
└── FocusManager
```

#### Image Processing Module
```
ImageProcessor
├── GrayscaleConverter
├── Resizer
├── ContrastAdjuster
├── DitheringProcessor
└── ESCPOSEncoder
```

#### Bluetooth Module
```
BluetoothManager
├── DeviceDiscoveryService
├── ConnectionManager
├── DataTransferService
└── PrinterStatusMonitor
```

#### UI Components
```
MainActivity
├── PreviewFragment
├── CaptureFragment
├── ConfirmationFragment
└── PrintStatusFragment
```

## Web App Architecture (PWA)

### Layers

1. **Presentation Layer**
   - **HTML/CSS**: Responsive UI components
   - **JavaScript Controllers**: Handle user interactions and UI updates

2. **Business Logic Layer**
   - **Camera Service**: Wrapper around getUserMedia API
   - **Image Processing Service**: Canvas-based image manipulation
   - **Bluetooth Service**: Web Bluetooth API integration

3. **Data Layer**
   - **Local Storage**: Browser localStorage for caching settings
   - **Service Worker**: Offline capability and background tasks

### Key Components

#### Camera Service
```javascript
class CameraService {
  async initialize()
  startPreview()
  captureImage()
  releaseCamera()
}
```

#### Image Processing Service
```javascript
class ImageProcessor {
  convertToGrayscale(imageData)
  resizeToPrinterWidth(imageData, width)
  applyDithering(imageData)
  encodeToESCPOS(imageData)
}
```

#### Bluetooth Service
```javascript
class BluetoothService {
  async discoverPrinters()
  async connectToPrinter(device)
  sendPrintData(data)
  disconnect()
}
```

## Data Flow

### Android App Data Flow
1. User opens app → CameraPreviewController starts camera preview
2. User taps capture → ImageCaptureController captures image
3. Image sent to ImageProcessor for conversion to B/W and resizing
4. Processed image encoded to ESC/POS format
5. BluetoothManager sends data to connected printer
6. PrinterStatusMonitor checks for completion or errors
7. UI updates with print status

### Web App Data Flow
1. User opens PWA → CameraService initializes camera
2. User taps capture → CameraService captures image
3. Image sent to ImageProcessor for conversion
4. Processed image encoded to ESC/POS format
5. BluetoothService sends data to connected printer
6. UI updates with print status

## Printer Integration

### ESC/POS Command Structure
```
[Initialization] → [Image Data] → [Line Feed] → [Cut Command]
```

### Image Data Format
- Width: 384 pixels (for 58mm printers)
- Height: Variable
- Encoding: Bit-packed monochrome data

### Communication Protocol
- **Classic Bluetooth SPP**: RFCOMM socket connection
- **BLE**: GATT characteristic for print data

## Security Considerations

### Data Privacy
- Images are processed locally and not transmitted over networks by default
- Optional local storage with user consent
- Clear opt-in for any cloud features

### Permissions
- Minimal permission set required:
  - CAMERA: For photo capture
  - BLUETOOTH_CONNECT/SCAN: For printer connection
  - WRITE_EXTERNAL_STORAGE: Only if local saving is enabled

## Error Handling

### Common Error Scenarios
1. **Camera Unavailable**: Show error and suggest checking device permissions
2. **Bluetooth Not Enabled**: Prompt user to enable Bluetooth
3. **Printer Not Found**: Show discovery UI to select printer
4. **Connection Lost**: Attempt reconnection or show error
5. **Paper Out**: Display clear message and retry option
6. **Print Quality Issues**: Suggest image adjustments

### Recovery Strategies
- Automatic retry for transient errors
- Graceful degradation of features
- Clear user guidance for resolution
- Logging for troubleshooting

## Performance Optimization

### Android App
- Use background threads for image processing
- Implement efficient memory management
- Optimize Bluetooth data transfer
- Cache frequently used resources

### Web App
- Use Web Workers for image processing
- Implement efficient canvas operations
- Optimize data transfer to printer
- Cache assets with service workers

## Testing Strategy

### Unit Testing
- Image processing algorithms
- ESC/POS encoding functions
- Bluetooth connection logic
- Error handling scenarios

### Integration Testing
- Camera integration
- Bluetooth communication
- End-to-end print workflows
- Cross-platform consistency

### User Acceptance Testing
- Usability testing with real users
- Performance benchmarking
- Compatibility testing with various printers
- Stress testing under event conditions