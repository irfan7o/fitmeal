# FitMeal - Quick Start Guide

## 🚀 Get Started in 3 Steps

### 1. Open Project
```
- Launch Android Studio
- Click "Open" 
- Select the "fitmeal" folder
- Wait for Gradle sync (automatic, ~2-5 minutes first time)
```

### 2. Run App
```
- Connect Android device OR start emulator
  (Must be API 26 / Android 8.0 or higher)
- Click green "Run" button ▶️
- Select your device
- Click "OK"
```

### 3. Test Features
```
- Grant camera permission when prompted
- Click "Use Sample" buttons to test without scanning
- Navigate tabs: Scan → Food → Account
- App always starts on Scan tab
```

---

## 📱 Testing the App

### Without Physical Products

1. **Test Barcode Scanning**
   - Go to Scan screen
   - Select "Barcode" tab
   - Click "Use Sample" button
   - View barcode: 8999999999999
   - Click "Save Product"

2. **Test Label OCR**
   - Go to Scan screen
   - Select "Label" tab
   - Click "Use Sample" button
   - See full nutrition analysis
   - Review health flags & recommendations
   - Click "Save Product"

3. **Test Meal Planning**
   - Go to Food tab
   - Click "Add" button on any meal (Breakfast, Lunch, Dinner, Snack)
   - Select a saved product
   - See it appear in meal plan

4. **Test User Profile**
   - Go to Account tab
   - Select a health goal
   - Check some dietary preferences
   - Mark health conditions
   - Select allergens
   - Click "Save Profile"
   - Return to Scan and use sample again
   - See personalized recommendations!

### With Real Products

1. **Scan Real Barcode**
   - Point camera at barcode
   - Keep steady and well-lit
   - Click capture button
   - Wait for detection

2. **Scan Real Label**
   - Point camera at nutrition label
   - Ensure text is clear and well-lit
   - Click capture button
   - OCR will extract text
   - Review parsed nutrients

---

## 🎯 What Each Screen Does

### 🔍 Scan Screen (Default)
**Purpose**: Scan products
- Toggle: Barcode | Label modes
- Camera preview with CameraX
- Capture button to take photo
- "Use Sample" for testing
- Auto-navigates to result screen

### 📊 Result Screen
**Purpose**: View analysis
- Shows all extracted data
- Nutrition table (7 nutrients)
- Ingredients list
- Health warning flags
- Personalized recommendations
- Debug OCR text (expandable)
- Save to database

### 🍽️ Food Screen
**Purpose**: Plan meals
- Today's meal plan
- 4 sections: Breakfast, Lunch, Dinner, Snack
- Add saved products to any meal
- Delete meals
- View product details

### 👤 Account Screen
**Purpose**: Customize profile
- Health goal (3 options)
- Dietary preferences (4 options)
- Health conditions (3 options)
- Allergens (4 options)
- Save profile (affects recommendations)

---

## 🎨 UI Features

### Theme
- Monochrome Material 3
- Light mode: Black on white
- Dark mode: White on black
- Automatically follows system preference

### Navigation
- Bottom bar always visible on main screens
- 3 tabs: Scan, Food, Account
- Always returns to Scan on app start

### Languages
- Automatically uses device language
- Supported: Indonesian (default), English
- Change in Android settings

---

## ⚙️ Configuration (Optional)

### Change Default Language
```kotlin
// Edit values/strings.xml (Indonesian)
// Edit values-en/strings.xml (English)
```

### Adjust Health Thresholds
```kotlin
// Edit: domain/engine/HealthEngine.kt
// Current: Sugar >10g, Sodium >400mg, SatFat >5g
```

### Customize Theme Colors
```kotlin
// Edit: ui/theme/Theme.kt
// Modify LightColorScheme / DarkColorScheme
```

### Add More Nutrients
```kotlin
// Edit: domain/model/NutrientInfo.kt (add field)
// Edit: domain/parser/NutritionParser.kt (add extractor)
// Edit: ui/scan/ScanResultScreen.kt (add display row)
```

---

## 🐛 Troubleshooting

### Problem: Gradle sync fails
**Solution**: 
- Check internet connection
- File → Invalidate Caches → Restart
- Update Android Studio

### Problem: App won't install
**Solution**:
- Enable USB debugging on device
- Check device is API 26+
- Try another USB cable/port

### Problem: Camera permission denied
**Solution**:
- Device Settings → Apps → FitMeal → Permissions → Camera → Allow
- Or use "Use Sample" buttons (no camera needed)

### Problem: Barcode not detected
**Solution**:
- Ensure good lighting
- Keep camera steady
- Try "Use Sample" to verify app works
- Check barcode is clear/undamaged

### Problem: OCR text incorrect
**Solution**:
- Improve lighting
- Hold camera steady
- Capture close-up of label
- Text must be clear and readable
- Try "Use Sample" to test parsing

### Problem: Wrong language showing
**Solution**:
- Change device language in Android settings
- Close and reopen app
- Default is Indonesian, English available

---

## 📊 Sample Test Data

### Sample Barcode
```
8999999999999 (EAN_13)
```

### Sample Nutrition Label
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

Ingredients: Wheat flour, sugar, vegetable oil, 
milk powder, cocoa powder, salt, raising agents
```

### Expected Results
- ✅ Energy: 120 kcal
- ✅ Protein: 3 g
- ✅ Total Fat: 4.5 g
- ✅ Saturated Fat: 2 g
- ✅ Carbs: 18 g
- ✅ Sugar: 12 g
- ✅ Sodium: 450 mg
- ⚠️ HIGH SUGAR (>10g)
- ⚠️ HIGH SODIUM (>400mg)
- ⚠️ CONTAINS ALLERGENS (milk, gluten)

---

## 🎓 Learning the Code

### Want to understand the architecture?
1. Start with `MainActivity.kt` - entry point
2. Check `ui/navigation/Screen.kt` - navigation routes
3. Look at ViewModels - state management
4. Study `domain/parser/NutritionParser.kt` - how OCR text is parsed
5. Review `domain/engine/HealthEngine.kt` - how recommendations work

### Want to add a feature?
1. Add domain model in `domain/model/`
2. Add database entity in `data/local/entity/`
3. Create repository in `data/repository/`
4. Build ViewModel in `ui/[feature]/`
5. Design screen in `ui/[feature]/`
6. Add strings to `res/values/strings.xml`

---

## 📚 Documentation Files

- `README.md` - Full app documentation
- `BUILD_INSTRUCTIONS.md` - Detailed build guide
- `FILE_STRUCTURE.md` - Complete file listing
- `PROJECT_SUMMARY.md` - Technical summary
- `QUICK_START.md` - This file!

---

## ✅ Ready to Go!

Your FitMeal app is **fully functional** and ready to use.

**Enjoy scanning! 🎉**

---

## 📞 Need Help?

- Check Logcat in Android Studio for error messages
- Review the README.md for detailed documentation
- Ensure all prerequisites are met (JDK 17, API 34 SDK)
- Verify device is API 26 or higher

**Happy coding! 🚀**
