package com.fitmeal.app.domain.model

data class UserProfile(
    val goal: HealthGoal = HealthGoal.MAINTAIN,
    
    // Dietary preferences
    val isVegetarian: Boolean = false,
    val isHalal: Boolean = false,
    val isLactoseIntolerant: Boolean = false,
    val isGlutenFree: Boolean = false,
    
    // Health conditions
    val hasHypertension: Boolean = false,
    val hasDiabetes: Boolean = false,
    val hasHighCholesterol: Boolean = false,
    
    // Allergens
    val allergenMilk: Boolean = false,
    val allergenSoy: Boolean = false,
    val allergenNuts: Boolean = false,
    val allergenGluten: Boolean = false
)
