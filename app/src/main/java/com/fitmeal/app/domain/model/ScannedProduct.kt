package com.fitmeal.app.domain.model

data class ScannedProduct(
    val id: Long = 0,
    val barcodeValue: String? = null,
    val barcodeFormat: String? = null,
    val ocrText: String? = null,
    val ingredientsText: String? = null,
    val nutrients: NutrientInfo = NutrientInfo(),
    val summary: String = "",
    val healthFlags: List<HealthFlag> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
