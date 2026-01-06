package com.fitmeal.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fitmeal.app.domain.model.HealthFlag
import com.fitmeal.app.domain.model.NutrientInfo
import com.fitmeal.app.domain.model.ScannedProduct

@Entity(tableName = "scanned_products")
data class ScannedProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val barcodeValue: String? = null,
    val barcodeFormat: String? = null,
    val ocrText: String? = null,
    val ingredientsText: String? = null,
    
    // Nutrients stored as individual columns
    val energyKcal: Double? = null,
    val proteinG: Double? = null,
    val totalFatG: Double? = null,
    val saturatedFatG: Double? = null,
    val carbohydrateG: Double? = null,
    val sugarG: Double? = null,
    val sodiumMg: Double? = null,
    
    val summary: String = "",
    val healthFlagsJson: String = "[]", // JSON array of HealthFlag names
    val recommendationsJson: String = "[]", // JSON array of strings
    val createdAt: Long = System.currentTimeMillis()
)

fun ScannedProductEntity.toDomain(): ScannedProduct {
    val healthFlags = try {
        com.google.gson.Gson().fromJson(healthFlagsJson, Array<String>::class.java)
            .mapNotNull { 
                try { HealthFlag.valueOf(it) } catch (e: Exception) { null }
            }
    } catch (e: Exception) {
        emptyList()
    }
    
    val recommendations = try {
        com.google.gson.Gson().fromJson(recommendationsJson, Array<String>::class.java).toList()
    } catch (e: Exception) {
        emptyList()
    }
    
    return ScannedProduct(
        id = id,
        barcodeValue = barcodeValue,
        barcodeFormat = barcodeFormat,
        ocrText = ocrText,
        ingredientsText = ingredientsText,
        nutrients = NutrientInfo(
            energyKcal = energyKcal,
            proteinG = proteinG,
            totalFatG = totalFatG,
            saturatedFatG = saturatedFatG,
            carbohydrateG = carbohydrateG,
            sugarG = sugarG,
            sodiumMg = sodiumMg
        ),
        summary = summary,
        healthFlags = healthFlags,
        recommendations = recommendations,
        createdAt = createdAt
    )
}

fun ScannedProduct.toEntity(): ScannedProductEntity {
    val gson = com.google.gson.Gson()
    return ScannedProductEntity(
        id = id,
        barcodeValue = barcodeValue,
        barcodeFormat = barcodeFormat,
        ocrText = ocrText,
        ingredientsText = ingredientsText,
        energyKcal = nutrients.energyKcal,
        proteinG = nutrients.proteinG,
        totalFatG = nutrients.totalFatG,
        saturatedFatG = nutrients.saturatedFatG,
        carbohydrateG = nutrients.carbohydrateG,
        sugarG = nutrients.sugarG,
        sodiumMg = nutrients.sodiumMg,
        summary = summary,
        healthFlagsJson = gson.toJson(healthFlags.map { it.name }),
        recommendationsJson = gson.toJson(recommendations),
        createdAt = createdAt
    )
}
