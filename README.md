# QR Code Scanner Android App

A simple and efficient Android application that scans QR codes using the device camera.

## Features

- Real-time QR code scanning using CameraX
- Google ML Kit for accurate barcode detection
- Clean and intuitive user interface
- Camera permission handling
- Display scanned results instantly

## Requirements

- Android Studio Arctic Fox or later
- Android SDK 24 (Android 7.0) or higher
- Physical Android device with camera (emulator may not work properly for camera features)

## Setup Instructions

1. **Open the project in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the QRCodeScanner folder and select it

2. **Sync Gradle**
   - Android Studio should automatically start syncing Gradle
   - If not, click "Sync Project with Gradle Files" in the toolbar

3. **Connect your Android device**
   - Enable Developer Options on your Android device
   - Enable USB Debugging
   - Connect device via USB cable

4. **Run the application**
   - Click the "Run" button (green play icon) in Android Studio
   - Select your connected device
   - The app will be installed and launched on your device

## How to Use

1. Launch the app
2. Grant camera permission when prompted
3. Point your camera at a QR code
4. The scanned result will appear at the bottom of the screen
5. A toast notification will also show the scanned content

## Technical Details

### Architecture
- **Language**: Java
- **UI Framework**: AndroidX with ConstraintLayout
- **Camera**: CameraX library for modern camera implementation
- **QR Detection**: Google ML Kit Barcode Scanning API

### Key Components

1. **MainActivity.java**: Handles camera setup, permissions, and UI
2. **QRCodeAnalyzer.java**: Processes camera frames and detects QR codes
3. **activity_main.xml**: Layout with camera preview and result display

### Dependencies

- AndroidX AppCompat & Material Design
- CameraX (camera2, core, lifecycle, view)
- ML Kit Barcode Scanning
- ConstraintLayout

## Customization

### Change scan frequency
In `QRCodeAnalyzer.java`, modify the throttle time:
```java
if (currentTimestamp - lastAnalyzedTimestamp >= 1000) // Change 1000 to your preferred milliseconds
```

### Support multiple barcode formats
In `QRCodeAnalyzer.java`, modify the scanner options:
```java
BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
    .setBarcodeFormats(
        Barcode.FORMAT_QR_CODE,
        Barcode.FORMAT_AZTEC,
        Barcode.FORMAT_CODE_128
    )
    .build();
```

### Customize scan frame appearance
Edit `scan_frame.xml` to change color, width, or shape.

## Troubleshooting

**Camera not starting**: Ensure camera permissions are granted in app settings

**App crashes on launch**: Check that your device meets minimum SDK requirements (API 24+)

**QR codes not detecting**: Ensure proper lighting and hold the device steady

## License

This project is provided as-is for educational and development purposes.

## Future Enhancements

- Save scan history
- Generate QR codes
- Share scanned content
- Flashlight toggle for low-light scanning
- Scan from gallery images
