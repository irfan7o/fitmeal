package com.fitmeal.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fitmeal.app.data.local.dao.MealPlanDao
import com.fitmeal.app.data.local.dao.ScannedProductDao
import com.fitmeal.app.data.local.entity.MealPlanItemEntity
import com.fitmeal.app.data.local.entity.ScannedProductEntity

@Database(
    entities = [
        ScannedProductEntity::class,
        MealPlanItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FitMealDatabase : RoomDatabase() {
    abstract fun scannedProductDao(): ScannedProductDao
    abstract fun mealPlanDao(): MealPlanDao
    
    companion object {
        @Volatile
        private var INSTANCE: FitMealDatabase? = null
        
        fun getInstance(context: Context): FitMealDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitMealDatabase::class.java,
                    "fitmeal_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
