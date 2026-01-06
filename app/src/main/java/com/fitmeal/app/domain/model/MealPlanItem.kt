package com.fitmeal.app.domain.model

import java.time.LocalDate

data class MealPlanItem(
    val id: Long = 0,
    val date: LocalDate = LocalDate.now(),
    val mealType: MealType,
    val productId: Long,
    val note: String? = null
)
