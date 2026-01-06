package com.fitmeal.app.data.repository

import com.fitmeal.app.data.local.dao.MealPlanDao
import com.fitmeal.app.data.local.entity.toDomain
import com.fitmeal.app.data.local.entity.toEntity
import com.fitmeal.app.domain.model.MealPlanItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class MealPlanRepository(
    private val mealPlanDao: MealPlanDao
) {
    fun getMealsByDate(date: LocalDate): Flow<List<MealPlanItem>> {
        return mealPlanDao.getMealsByDate(date.toString()).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    suspend fun addMeal(meal: MealPlanItem): Long {
        return mealPlanDao.insertMeal(meal.toEntity())
    }
    
    suspend fun deleteMeal(meal: MealPlanItem) {
        mealPlanDao.deleteMeal(meal.toEntity())
    }
}
