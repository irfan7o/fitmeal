# FitMeal - Food Scanner Android App

A modern Android application built with Kotlin, Jetpack Compose, and Material 3 that helps users make informed food choices by scanning product barcodes and nutrition labels.

## Features

### Core Functionality
- **Barcode Scanning**: Scan product barcodes using ML Kit
- **OCR Label Scanning**: Extract nutrition facts and ingredients from product labels
- **Nutrition Analysis**: Parse and display detailed nutritional information
- **Health Warnings**: Get personalized health flags based on your profile
- **Meal Planning**: Organize scanned products into daily meal plans
- **User Profile**: Customize recommendations based on health conditions and dietary preferences

### Technical Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM + Repository Pattern
- **Database**: Room for local persistence
- **Preferences**: DataStore for user profile
- **Camera**: CameraX for camera functionality
- **ML**: Google ML Kit for barcode scanning and OCR
- **Navigation**: Navigation Compose
- **Min SDK**: 26 (Android 8.0)

## Project Structure

```
app/
├── src/main/
│   ├── java/com/fitmeal/app/
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── dao/          # Room DAOs
│   │   │   │   ├── entity/       # Room entities
│   │   │   │   └── FitMealDatabase.kt
│   │   │   ├── preferences/      # DataStore
│   │   │   └── repository/       # Repository layer
│   │   ├── domain/
│   │   │   ├── engine/           # Health analysis engine
│   │   │   ├── model/            # Domain models
│   │   │   ├── parser/           # Nutrition parser
│   │   │   └── scanner/          # ML Kit wrappers
│   │   ├── ui/
│   │   │   ├── account/          # Account screen
│   │   │   ├── food/             # Food/meal planning screen
│   │   │   ├── scan/             # Scan & result screens
│   │   │   ├── navigation/       # Navigation setup
│   │   │   └── theme/            # Material 3 theme
│   │   └── MainActivity.kt
│   ├── res/
│   │   ├── values/               # Indonesian strings (default)
│   │   └── values-en/            # English strings
│   └── AndroidManifest.xml
└── build.gradle.kts
```

## Building the Project

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK with API 34

### Steps to Build
1. Open the project in Android Studio
2. Sync Gradle files
3. Run the app on an emulator or physical device

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Run tests
./gradlew test
```

## Features Overview

### 1. Scan Screen (Default Landing)
- Toggle between Barcode and Label scanning modes
- Live camera preview with CameraX
- Capture and process images with ML Kit
- "Use Sample" button for testing without camera

### 2. Scan Result Screen
- Display parsed nutrition facts
- Show ingredients list
- Health flags (high sugar, sodium, saturated fat, allergens)
- Personalized recommendations based on user profile
- Save product to database

### 3. Food Screen
- View today's meal plan
- Four meal categories: Breakfast, Lunch, Dinner, Snack
- Add saved products to meal plan
- Delete meals from plan

### 4. Account Screen
- Set health goal (lose weight, maintain, gain muscle)
- Configure dietary preferences (vegetarian, halal, lactose intolerant, gluten-free)
- Mark health conditions (hypertension, diabetes, high cholesterol)
- Select allergens (milk, soy, nuts, gluten)

## Localization

The app supports two languages:
- **Indonesian** (default): `res/values/strings.xml`
- **English**: `res/values-en/strings.xml`

## Theme

Modern monochrome Material 3 theme:
- **Light mode**: Black on white with grayscale accents
- **Dark mode**: White on black with grayscale accents
- Clean, minimal design with good spacing

## Health Analysis

The app analyzes products based on:

### Thresholds
- High sugar: > 10g per serving
- High sodium: > 400mg per serving
- High saturated fat: > 5g per serving

### Allergen Detection
Keywords searched in ingredients:
- Milk/Susu
- Soy/Kedelai
- Peanuts/Kacang
- Gluten/Gandum/Wheat

### Personalized Recommendations
- Diabetes → warns about high sugar
- Hypertension → warns about high sodium
- High cholesterol → warns about saturated fat
- Lactose intolerant → warns about dairy
- Custom allergens → warns when detected

## Sample Data

Press "Use Sample" button in Scan screen for testing:

**Sample Barcode**: `8999999999999`

**Sample Label Text**:
```
NUTRITION FACTS
Per Serving (30g)

Energy: 120 kcal
Protein: 3 g
Total Fat: 4.5 g
Saturated Fat: 2 g
Carbohydrate: 18 g
Sugar: 12 g
Sodium: 450 mg

Ingredients: Wheat flour, sugar, vegetable oil, milk powder, cocoa powder, salt, raising agents
```

## Permissions

The app requires:
- **CAMERA**: For scanning barcodes and labels

Permissions are requested at runtime with proper UI feedback.

## Database Schema

### ScannedProducts Table
- id (PK, auto-increment)
- barcodeValue, barcodeFormat
- ocrText, ingredientsText
- Nutrition columns (energy, protein, fat, etc.)
- summary, healthFlags, recommendations
- createdAt timestamp

### MealPlanItems Table
- id (PK, auto-increment)
- dateIso (ISO-8601 date string)
- mealType (BREAKFAST/LUNCH/DINNER/SNACK)
- productId (FK to ScannedProducts)
- note (optional)

## Navigation

Bottom navigation with 3 tabs:
- **Scan** (default on app start)
- **Food** (meal planning)
- **Account** (user profile)

The app always starts on the Scan screen and does NOT restore the last tab.

## Future Enhancements

Potential improvements:
- Online barcode database integration (Open Food Facts API)
- Nutrition goal tracking with daily summaries
- Barcode history and favorites
- Export meal plans
- Camera live barcode detection (currently capture-based)
- Multi-language OCR support
- Recipe suggestions based on saved products

## License

This is a demo project created for educational purposes.

## Contributing

Feel free to fork and improve the app!
