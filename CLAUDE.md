# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build and Run Commands

```bash
# Build the project
./gradlew build

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run tests
./gradlew test

# Run instrumented tests (requires connected device or emulator)
./gradlew connectedAndroidTest

# Clean build artifacts
./gradlew clean

# Install debug APK to connected device
./gradlew installDebug
```

## Project Architecture

### Overview
PantryApp is an Android QR code scanner application that manages pantry inventory. It combines camera-based QR scanning with Room database storage for tracking scanned items with custom labels.

### Core Components

**Activity Flow:**
- `StartActivity` → Entry point with "Scan" and "Inventory" buttons
- `MainActivity` → Camera scanning interface using CameraX
- `ResultActivity` → Display scanned code with labels and remove option
- `InventoryActivity` → ListView of all scanned codes with their labels

**Database Layer (Room):**
- `AppDatabase` (version 3) - Central database with `.fallbackToDestructiveMigration()` and `.allowMainThreadQueries()`
- Entities: `ScannedCode`, `Label`, `ScannedCodeLabelJoin` (many-to-many junction table)
- DAOs: `ScannedCodeDao`, `LabelDao`, `ScannedCodeLabelJoinDao`
- `ScannedCodeWithLabels` - Relation object using `@Embedded` and `@Junction` for querying codes with their labels

**Camera & Scanning:**
- CameraX library handles camera preview and lifecycle
- `QRCodeAnalyzer` - Processes camera frames using ML Kit Barcode Scanning
- `CodeScannerAnalyzer` - Additional analyzer implementation
- Scanner supports QR codes and other barcode formats

### Key Technical Details

**Database Configuration:**
- Database name: `"database-name"`
- Uses `.allowMainThreadQueries()` - all database operations run on main thread (not recommended for production)
- Uses `.fallbackToDestructiveMigration()` - schema changes will wipe data

**Many-to-Many Relationship:**
The app implements a many-to-many relationship between scanned codes and labels:
- Each `ScannedCode` can have multiple `Label` objects
- Each `Label` can be associated with multiple `ScannedCode` objects
- `ScannedCodeLabelJoin` acts as the junction table
- Query using `ScannedCodeWithLabels` to retrieve codes with their associated labels

**View Binding:**
The project uses View Binding (enabled in `app/build.gradle`), though some activities still use `findViewById()`.

**Package Structure:**
- `com.example.qrcodescanner` - Main package
- `com.example.qrcodescanner.model` - Database entities, DAOs, and relation objects

## Dependencies

- **AndroidX**: AppCompat 1.6.1, Material 1.11.0, ConstraintLayout 2.1.4
- **CameraX**: Version 1.3.1 (core, camera2, lifecycle, view)
- **ML Kit**: Barcode Scanning 17.2.0
- **Room**: Version 2.6.1 (runtime, compiler)

## SDK Requirements

- **compileSdk**: 34
- **minSdk**: 24 (Android 7.0)
- **targetSdk**: 34
- **Java**: Version 1.8 (sourceCompatibility & targetCompatibility)

## Testing

Physical Android device with camera required for full functionality. Camera features may not work properly in emulator.
