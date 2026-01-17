# Photo Booth System - Directory Structure

## Project Root
```
photo-booth-system/
├── README.md
├── PROJECT_PLAN.md
├── REQUIREMENTS.md
├── ARCHITECTURE.md
├── DIRECTORY_STRUCTURE.md
├── android-app/
├── web-app/
└── documentation/
```

## Android App Structure
```
android-app/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/
│   │   │   │       └── photobooth/
│   │   │   │           ├── MainActivity.kt
│   │   │   │           ├── ui/
│   │   │   │           │   ├── theme/
│   │   │   │           │   └── components/
│   │   │   │           ├── camera/
│   │   │   │           │   ├── CameraManager.kt
│   │   │   │           │   ├── CameraPreview.kt
│   │   │   │           │   └── ImageCapture.kt
│   │   │   │           ├── bluetooth/
│   │   │   │           │   ├── BluetoothManager.kt
│   │   │   │           │   ├── DeviceDiscovery.kt
│   │   │   │           │   └── PrinterConnection.kt
│   │   │   │           ├── image/
│   │   │   │           │   ├── ImageProcessor.kt
│   │   │   │           │   ├── GrayscaleConverter.kt
│   │   │   │           │   ├── Resizer.kt
│   │   │   │           │   └── ESCPOSEncoder.kt
│   │   │   │           ├── print/
│   │   │   │           │   ├── PrintManager.kt
│   │   │   │           │   └── PrintQueue.kt
│   │   │   │           ├── data/
│   │   │   │           │   ├── model/
│   │   │   │           │   ├── repository/
│   │   │   │           │   └── local/
│   │   │   │           ├── viewModel/
│   │   │   │           │   ├── MainViewModel.kt
│   │   │   │           │   ├── CameraViewModel.kt
│   │   │   │           │   └── PrintViewModel.kt
│   │   │   │           └── utils/
│   │   │   ├── res/
│   │   │   │   ├── drawable/
│   │   │   │   ├── layout/
│   │   │   │   ├── mipmap/
│   │   │   │   ├── values/
│   │   │   │   └── xml/
│   │   │   ├── AndroidManifest.xml
│   │   │   └── assets/
│   │   └── test/
│   └── build.gradle
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle
```

## Web App Structure
```
web-app/
├── index.html
├── manifest.json
├── service-worker.js
├── css/
│   ├── styles.css
│   └── responsive.css
├── js/
│   ├── main.js
│   ├── camera.js
│   ├── bluetooth.js
│   ├── image-processing.js
│   ├── ui.js
│   └── utils.js
├── assets/
│   ├── icons/
│   └── images/
├── components/
│   ├── camera-preview.html
│   ├── capture-button.html
│   └── print-status.html
└── lib/
    └── (third-party libraries if any)
```

## Documentation Structure
```
documentation/
├── api/
│   ├── android/
│   │   ├── camera-api.md
│   │   ├── bluetooth-api.md
│   │   └── print-api.md
│   └── web/
│       ├── camera-api.md
│       ├── bluetooth-api.md
│       └── print-api.md
├── guides/
│   ├── installation-guide.md
│   ├── user-manual.md
│   └── troubleshooting.md
├── diagrams/
│   ├── architecture-diagram.svg
│   ├── data-flow-diagram.svg
│   └── ui-mockups/
└── testing/
    ├── test-plan.md
    ├── test-cases.md
    └── test-results/
```