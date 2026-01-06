# FitMeal Android App - Complete File Structure

## Root Files
```
fitmeal/
├── .gitignore
├── README.md
├── BUILD_INSTRUCTIONS.md
├── build.gradle.kts                    # Root build configuration
├── settings.gradle.kts                 # Project settings
├── gradle.properties                   # Gradle properties
└── gradle/
    └── wrapper/
        └── gradle-wrapper.properties   # Gradle wrapper config
```

## App Module Structure
```
app/
├── build.gradle.kts                    # App-level build configuration
├── proguard-rules.pro                  # ProGuard rules
└── src/
    └── main/
        ├── AndroidManifest.xml         # App manifest with permissions
        ├── java/com/fitmeal/app/
        │   ├── MainActivity.kt          # Main entry point
        │   │
        │   ├── data/                    # Data layer
        │   │   ├── local/
        │   │   │   ├── FitMealDatabase.kt
        │   │   │   ├── dao/
        │   │   │   │   ├── ScannedProductDao.kt
        │   │   │   │   └── MealPlanDao.kt
        │   │   │   └── entity/
        │   │   │       ├── ScannedProductEntity.kt
        │   │   │       └── MealPlanItemEntity.kt
        │   │   ├── preferences/
        │   │   │   └── UserProfileDataStore.kt
        │   │   └── repository/
        │   │       ├── ProductRepository.kt
        │   │       ├── MealPlanRepository.kt
        │   │       └── UserProfileRepository.kt
        │   │
        │   ├── domain/                  # Domain layer
        │   │   ├── engine/
        │   │   │   └── HealthEngine.kt  # Health analysis & recommendations
        │   │   ├── model/
        │   │   │   ├── HealthGoal.kt
        │   │   │   ├── HealthFlag.kt
        │   │   │   ├── MealType.kt
        │   │   │   ├── MealPlanItem.kt
        │   │   │   ├── NutrientInfo.kt
        │   │   │   ├── ScannedProduct.kt
        │   │   │   └── UserProfile.kt
        │   │   ├── parser/
        │   │   │   └── NutritionParser.kt  # OCR text parsing
        │   │   └── scanner/
        │   │       ├── BarcodeScanner.kt   # ML Kit barcode wrapper
        │   │       └── OcrScanner.kt       # ML Kit OCR wrapper
        │   │
        │   └── ui/                      # UI layer (Compose)
        │       ├── account/
        │       │   ├── AccountScreen.kt
        │       │   └── AccountViewModel.kt
        │       ├── food/
        │       │   ├── FoodScreen.kt
        │       │   └── FoodViewModel.kt
        │       ├── scan/
        │       │   ├── ScanScreen.kt
        │       │   ├── ScanViewModel.kt
        │       │   ├── ScanResultScreen.kt
        │       │   └── ScanResultViewModel.kt
        │       ├── navigation/
        │       │   └── Screen.kt
        │       └── theme/
        │           ├── Theme.kt         # Material 3 monochrome theme
        │           └── Type.kt          # Typography
        │
        └── res/                         # Resources
            ├── drawable/
            │   └── ic_launcher_foreground.xml
            ├── mipmap-anydpi-v26/
            │   ├── ic_launcher.xml
            │   └── ic_launcher_round.xml
            ├── mipmap-hdpi/
            │   └── ic_launcher_foreground.xml
            ├── values/
            │   ├── colors.xml
            │   ├── strings.xml          # Indonesian (default)
            │   └── themes.xml           # Light theme
            ├── values-en/
            │   └── strings.xml          # English
            └── values-night/
                └── themes.xml           # Dark theme
```

## Key File Descriptions

### Configuration Files
- **build.gradle.kts (root)**: Plugin versions for Android, Kotlin, KSP
- **build.gradle.kts (app)**: Dependencies (Compose, Room, ML Kit, CameraX, etc.)
- **AndroidManifest.xml**: Permissions (CAMERA), MainActivity, ML Kit metadata

### Data Layer
- **FitMealDatabase**: Room database with 2 tables
- **DAOs**: Database access objects for products and meal plans
- **Entities**: Room entities with domain model converters
- **DataStore**: User profile preferences storage
- **Repositories**: Clean data access layer

### Domain Layer
- **Models**: Pure Kotlin data classes (no Android dependencies)
- **HealthEngine**: Analyzes nutrients, generates flags & recommendations
- **NutritionParser**: Parses OCR text to extract nutrients & ingredients
- **Scanners**: Wrappers for ML Kit barcode and text recognition

### UI Layer (Compose)
- **MainActivity**: Entry point with NavHost and bottom navigation
- **Screens**: 4 main screens (Scan, ScanResult, Food, Account)
- **ViewModels**: State management with StateFlow
- **Navigation**: Sealed class for type-safe routes
- **Theme**: Monochrome Material 3 with dark/light modes

### Resources
- **strings.xml**: Bilingual support (Indonesian default, English)
- **themes.xml**: Material 3 theme configuration
- **icons**: Launcher icons (placeholder vectors)

## Total File Count
- **Kotlin Files**: 31
- **XML Files**: 12
- **Build Files**: 4
- **Documentation**: 3

**Total: 50 files**

## Build Output
When built, generates:
- `app-debug.apk` (in `app/build/outputs/apk/debug/`)
- `app-release.apk` (if signed, in `app/build/outputs/apk/release/`)

## Dependencies Summary
```kotlin
// Core: Kotlin, AndroidX Core, Compose BOM
// UI: Material 3, Navigation Compose
// Architecture: ViewModel, Lifecycle, Room, DataStore
// Camera: CameraX (Core, Camera2, Lifecycle, View)
// ML: ML Kit Barcode Scanning, Text Recognition
// Utils: Accompanist Permissions, Gson
```

## Features Implemented
✅ Barcode scanning with ML Kit
✅ OCR text recognition with ML Kit
✅ Nutrition parsing (7 nutrients)
✅ Ingredients extraction
✅ Health flag system (4 flags)
✅ Personalized recommendations
✅ Room database persistence
✅ DataStore user preferences
✅ Meal planning (4 meal types)
✅ Material 3 monochrome theme
✅ Dark/Light mode support
✅ Bilingual (Indonesian/English)
✅ CameraX integration
✅ Runtime permissions
✅ MVVM + Repository architecture
✅ Navigation Compose
✅ Bottom navigation (3 tabs)
✅ Sample data for testing

## Next Steps for Development
1. Open project in Android Studio
2. Sync Gradle (automatic)
3. Run on device/emulator (API 26+)
4. Test camera permission flow
5. Try "Use Sample" buttons
6. Customize launcher icons (optional)
7. Test with real products
8. Build release APK for distribution
