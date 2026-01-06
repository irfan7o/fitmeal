package com.fitmeal.app.data.local.dao

import androidx.room.*
import com.fitmeal.app.data.local.entity.MealPlanItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {
    @Query("SELECT * FROM meal_plan_items WHERE dateIso = :dateIso ORDER BY mealType")
    fun getMealsByDate(dateIso: String): Flow<List<MealPlanItemEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealPlanItemEntity): Long
    
    @Delete
    suspend fun deleteMeal(meal: MealPlanItemEntity)
    
    @Query("DELETE FROM meal_plan_items WHERE dateIso = :dateIso")
    suspend fun deleteMealsByDate(dateIso: String)
}
