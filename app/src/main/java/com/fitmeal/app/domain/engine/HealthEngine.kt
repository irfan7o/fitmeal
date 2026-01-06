package com.fitmeal.app.domain.engine

import com.fitmeal.app.domain.model.HealthFlag
import com.fitmeal.app.domain.model.NutrientInfo
import com.fitmeal.app.domain.model.UserProfile

class HealthEngine {
    
    fun analyzeProduct(
        nutrients: NutrientInfo,
        ingredientsText: String?,
        userProfile: UserProfile
    ): AnalysisResult {
        val healthFlags = mutableListOf<HealthFlag>()
        val recommendations = mutableListOf<String>()
        
        // Check nutrients against thresholds
        nutrients.sugarG?.let { sugar ->
            if (sugar > 10) {
                healthFlags.add(HealthFlag.HIGH_SUGAR)
            }
        }
        
        nutrients.sodiumMg?.let { sodium ->
            if (sodium > 400) {
                healthFlags.add(HealthFlag.HIGH_SODIUM)
            }
        }
        
        nutrients.saturatedFatG?.let { satFat ->
            if (satFat > 5) {
                healthFlags.add(HealthFlag.HIGH_SAT_FAT)
            }
        }
        
        // Check allergens
        val containsAllergens = ingredientsText?.let { ingredients ->
            detectAllergens(ingredients, userProfile)
        } ?: false
        
        if (containsAllergens) {
            healthFlags.add(HealthFlag.CONTAINS_ALLERGENS)
        }
        
        // Generate recommendations based on profile
        if (userProfile.hasDiabetes && healthFlags.contains(HealthFlag.HIGH_SUGAR)) {
            recommendations.add("⚠️ High sugar content. Not recommended for diabetics.")
        }
        
        if (userProfile.hasHypertension && healthFlags.contains(HealthFlag.HIGH_SODIUM)) {
            recommendations.add("⚠️ High sodium content. Avoid if you have hypertension.")
        }
        
        if (userProfile.hasHighCholesterol && healthFlags.contains(HealthFlag.HIGH_SAT_FAT)) {
            recommendations.add("⚠️ High saturated fat. Not suitable for high cholesterol.")
        }
        
        if (userProfile.isLactoseIntolerant && ingredientsText?.let { 
            it.contains("milk", ignoreCase = true) || it.contains("susu", ignoreCase = true)
        } == true) {
            recommendations.add("⚠️ Contains dairy. Not suitable for lactose intolerance.")
        }
        
        if (containsAllergens) {
            recommendations.add("⚠️ Contains allergens you're sensitive to. Check label carefully.")
        }
        
        if ((userProfile.isVegetarian || userProfile.isHalal) && ingredientsText != null) {
            val suspiciousWords = listOf("meat", "daging", "gelatin", "pork", "babi")
            if (suspiciousWords.any { ingredientsText.contains(it, ignoreCase = true) }) {
                recommendations.add("ℹ️ May contain animal products. Verify label manually.")
            }
        }
        
        // Generate summary
        val summary = generateSummary(nutrients, healthFlags)
        
        return AnalysisResult(
            healthFlags = healthFlags,
            recommendations = recommendations,
            summary = summary
        )
    }
    
    private fun detectAllergens(ingredients: String, profile: UserProfile): Boolean {
        val lowerIngredients = ingredients.lowercase()
        
        if (profile.allergenMilk && (lowerIngredients.contains("milk") || lowerIngredients.contains("susu"))) {
            return true
        }
        
        if (profile.allergenSoy && (lowerIngredients.contains("soy") || lowerIngredients.contains("kedelai"))) {
            return true
        }
        
        if (profile.allergenNuts && (lowerIngredients.contains("peanut") || lowerIngredients.contains("kacang"))) {
            return true
        }
        
        if (profile.allergenGluten && (lowerIngredients.contains("gluten") || lowerIngredients.contains("gandum") || lowerIngredients.contains("wheat"))) {
            return true
        }
        
        return false
    }
    
    private fun generateSummary(nutrients: NutrientInfo, flags: List<HealthFlag>): String {
        val parts = mutableListOf<String>()
        
        nutrients.energyKcal?.let { parts.add("${it.toInt()} kcal") }
        
        if (flags.isEmpty()) {
            parts.add("No major health concerns")
        } else {
            val flagDescriptions = flags.map { flag ->
                when (flag) {
                    HealthFlag.HIGH_SUGAR -> "high sugar"
                    HealthFlag.HIGH_SODIUM -> "high sodium"
                    HealthFlag.HIGH_SAT_FAT -> "high saturated fat"
                    HealthFlag.CONTAINS_ALLERGENS -> "contains allergens"
                }
            }
            parts.add("Warning: ${flagDescriptions.joinToString(", ")}")
        }
        
        return parts.joinToString(" • ")
    }
    
    data class AnalysisResult(
        val healthFlags: List<HealthFlag>,
        val recommendations: List<String>,
        val summary: String
    )
}
