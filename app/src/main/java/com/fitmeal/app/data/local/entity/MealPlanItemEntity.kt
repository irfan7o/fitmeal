package com.fitmeal.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fitmeal.app.domain.model.MealPlanItem
import com.fitmeal.app.domain.model.MealType
import java.time.LocalDate

@Entity(tableName = "meal_plan_items")
data class MealPlanItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateIso: String, // ISO-8601 format (yyyy-MM-dd)
    val mealType: String, // MealType enum name
    val productId: Long,
    val note: String? = null
)

fun MealPlanItemEntity.toDomain(): MealPlanItem {
    return MealPlanItem(
        id = id,
        date = LocalDate.parse(dateIso),
        mealType = MealType.valueOf(mealType),
        productId = productId,
        note = note
    )
}

fun MealPlanItem.toEntity(): MealPlanItemEntity {
    return MealPlanItemEntity(
        id = id,
        dateIso = date.toString(),
        mealType = mealType.name,
        productId = productId,
        note = note
    )
}
