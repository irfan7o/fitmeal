# FitMeal Android App - Build Instructions

## Quick Start

1. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to this folder and click OK
   - Wait for Gradle sync to complete

2. **Sync Dependencies**
   - Android Studio will automatically sync Gradle
   - If not, click "Sync Project with Gradle Files" button in toolbar
   - Wait for all dependencies to download

3. **Add Launcher Icons (Optional)**
   The project includes placeholder launcher icons. For production:
   - Right-click `res` folder → New → Image Asset
   - Configure icon with your design
   - Or use the default placeholder icons

4. **Run the App**
   - Connect an Android device (API 26+) or start an emulator
   - Click the "Run" button (green play icon) or press Shift+F10
   - Select your device and click OK

## Manual Build Commands

```bash
# Windows
gradlew.bat assembleDebug
gradlew.bat installDebug

# Linux/Mac
./gradlew assembleDebug
./gradlew installDebug
```

## Testing Without Device

Use the Android emulator:
1. Tools → Device Manager
2. Create Virtual Device
3. Select Pixel 5 or similar
4. Choose system image (API 26 or higher)
5. Finish and launch emulator

## First Run

1. Grant camera permission when prompted
2. Try "Use Sample" buttons to test without scanning
3. Navigate to Account tab to set up your profile
4. Return to Scan tab (it's always the default)

## Troubleshooting

**Gradle sync fails:**
- Check internet connection
- Invalidate Caches: File → Invalidate Caches → Invalidate and Restart

**Build errors:**
- Ensure you have JDK 17 installed
- Check Android SDK is properly installed (API 34)

**App crashes on start:**
- Check Logcat for error messages
- Ensure minSdk 26 device/emulator

**Camera not working:**
- Grant camera permission in app settings
- Use "Use Sample" buttons for testing without camera

## Project Requirements

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK API 34
- Gradle 8.2 (included via wrapper)
- Minimum device: Android 8.0 (API 26)

## Key Dependencies

- Jetpack Compose (UI)
- Room (Database)
- DataStore (Preferences)
- CameraX (Camera)
- ML Kit (Barcode + OCR)
- Navigation Compose

All dependencies are automatically downloaded during Gradle sync.
