package com.fitmeal.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.fitmeal.app.domain.model.HealthGoal
import com.fitmeal.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_profile")

class UserProfileDataStore(private val context: Context) {
    
    private object PreferencesKeys {
        val GOAL = stringPreferencesKey("goal")
        
        val IS_VEGETARIAN = booleanPreferencesKey("is_vegetarian")
        val IS_HALAL = booleanPreferencesKey("is_halal")
        val IS_LACTOSE_INTOLERANT = booleanPreferencesKey("is_lactose_intolerant")
        val IS_GLUTEN_FREE = booleanPreferencesKey("is_gluten_free")
        
        val HAS_HYPERTENSION = booleanPreferencesKey("has_hypertension")
        val HAS_DIABETES = booleanPreferencesKey("has_diabetes")
        val HAS_HIGH_CHOLESTEROL = booleanPreferencesKey("has_high_cholesterol")
        
        val ALLERGEN_MILK = booleanPreferencesKey("allergen_milk")
        val ALLERGEN_SOY = booleanPreferencesKey("allergen_soy")
        val ALLERGEN_NUTS = booleanPreferencesKey("allergen_nuts")
        val ALLERGEN_GLUTEN = booleanPreferencesKey("allergen_gluten")
    }
    
    val userProfile: Flow<UserProfile> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserProfile(
                goal = try {
                    HealthGoal.valueOf(preferences[PreferencesKeys.GOAL] ?: HealthGoal.MAINTAIN.name)
                } catch (e: Exception) {
                    HealthGoal.MAINTAIN
                },
                isVegetarian = preferences[PreferencesKeys.IS_VEGETARIAN] ?: false,
                isHalal = preferences[PreferencesKeys.IS_HALAL] ?: false,
                isLactoseIntolerant = preferences[PreferencesKeys.IS_LACTOSE_INTOLERANT] ?: false,
                isGlutenFree = preferences[PreferencesKeys.IS_GLUTEN_FREE] ?: false,
                hasHypertension = preferences[PreferencesKeys.HAS_HYPERTENSION] ?: false,
                hasDiabetes = preferences[PreferencesKeys.HAS_DIABETES] ?: false,
                hasHighCholesterol = preferences[PreferencesKeys.HAS_HIGH_CHOLESTEROL] ?: false,
                allergenMilk = preferences[PreferencesKeys.ALLERGEN_MILK] ?: false,
                allergenSoy = preferences[PreferencesKeys.ALLERGEN_SOY] ?: false,
                allergenNuts = preferences[PreferencesKeys.ALLERGEN_NUTS] ?: false,
                allergenGluten = preferences[PreferencesKeys.ALLERGEN_GLUTEN] ?: false
            )
        }
    
    suspend fun updateUserProfile(profile: UserProfile) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GOAL] = profile.goal.name
            
            preferences[PreferencesKeys.IS_VEGETARIAN] = profile.isVegetarian
            preferences[PreferencesKeys.IS_HALAL] = profile.isHalal
            preferences[PreferencesKeys.IS_LACTOSE_INTOLERANT] = profile.isLactoseIntolerant
            preferences[PreferencesKeys.IS_GLUTEN_FREE] = profile.isGlutenFree
            
            preferences[PreferencesKeys.HAS_HYPERTENSION] = profile.hasHypertension
            preferences[PreferencesKeys.HAS_DIABETES] = profile.hasDiabetes
            preferences[PreferencesKeys.HAS_HIGH_CHOLESTEROL] = profile.hasHighCholesterol
            
            preferences[PreferencesKeys.ALLERGEN_MILK] = profile.allergenMilk
            preferences[PreferencesKeys.ALLERGEN_SOY] = profile.allergenSoy
            preferences[PreferencesKeys.ALLERGEN_NUTS] = profile.allergenNuts
            preferences[PreferencesKeys.ALLERGEN_GLUTEN] = profile.allergenGluten
        }
    }
}
