package com.fitmeal.app.domain.parser

import com.fitmeal.app.domain.model.NutrientInfo

class NutritionParser {
    
    fun parse(text: String): ParseResult {
        val nutrients = extractNutrients(text)
        val ingredients = extractIngredients(text)
        
        return ParseResult(
            nutrients = nutrients,
            ingredientsText = ingredients
        )
    }
    
    private fun extractNutrients(text: String): NutrientInfo {
        val lines = text.lines()
        
        return NutrientInfo(
            energyKcal = extractEnergy(lines),
            proteinG = extractProtein(lines),
            totalFatG = extractTotalFat(lines),
            saturatedFatG = extractSaturatedFat(lines),
            carbohydrateG = extractCarbohydrate(lines),
            sugarG = extractSugar(lines),
            sodiumMg = extractSodium(lines)
        )
    }
    
    private fun extractEnergy(lines: List<String>): Double? {
        val keywords = listOf("energy", "energi", "kalori", "calories")
        return findNutrientValue(lines, keywords, "kcal|kkal")
    }
    
    private fun extractProtein(lines: List<String>): Double? {
        val keywords = listOf("protein")
        return findNutrientValue(lines, keywords, "g|gram")
    }
    
    private fun extractTotalFat(lines: List<String>): Double? {
        val keywords = listOf("total fat", "lemak total", "fat", "lemak")
        return findNutrientValue(lines, keywords, "g|gram")
    }
    
    private fun extractSaturatedFat(lines: List<String>): Double? {
        val keywords = listOf("saturated fat", "lemak jenuh", "jenuh")
        return findNutrientValue(lines, keywords, "g|gram")
    }
    
    private fun extractCarbohydrate(lines: List<String>): Double? {
        val keywords = listOf("carbohydrate", "karbohidrat", "carbs")
        return findNutrientValue(lines, keywords, "g|gram")
    }
    
    private fun extractSugar(lines: List<String>): Double? {
        val keywords = listOf("sugar", "gula")
        return findNutrientValue(lines, keywords, "g|gram")
    }
    
    private fun extractSodium(lines: List<String>): Double? {
        val keywords = listOf("sodium", "natrium", "garam", "salt")
        return findNutrientValue(lines, keywords, "mg|milligram")
    }
    
    private fun findNutrientValue(
        lines: List<String>,
        keywords: List<String>,
        unitPattern: String
    ): Double? {
        for (line in lines) {
            val lowerLine = line.lowercase()
            
            // Check if line contains any keyword
            if (keywords.any { keyword -> lowerLine.contains(keyword.lowercase()) }) {
                // Try to extract number
                // Pattern: digits with optional decimal, followed by optional space and unit
                val pattern = """(\d+(?:[.,]\d+)?)\s*(?:$unitPattern)?""".toRegex(RegexOption.IGNORE_CASE)
                val match = pattern.find(line)
                
                if (match != null) {
                    val valueStr = match.groupValues[1].replace(",", ".")
                    return valueStr.toDoubleOrNull()
                }
            }
        }
        return null
    }
    
    private fun extractIngredients(text: String): String? {
        val lines = text.lines()
        val keywords = listOf(
            "ingredients",
            "komposisi",
            "bahan-bahan",
            "bahan",
            "composition"
        )
        
        for (i in lines.indices) {
            val line = lines[i].lowercase()
            
            if (keywords.any { keyword -> line.contains(keyword) }) {
                // Get current line and next few lines
                val ingredientLines = mutableListOf<String>()
                
                // Add current line if it has content after keyword
                val afterKeyword = lines[i].substringAfter(":", "").trim()
                if (afterKeyword.isNotEmpty()) {
                    ingredientLines.add(afterKeyword)
                }
                
                // Add next lines until we hit another section or empty line
                for (j in (i + 1) until minOf(i + 5, lines.size)) {
                    val nextLine = lines[j].trim()
                    if (nextLine.isEmpty()) break
                    
                    // Stop if we hit another nutrient section
                    val isNutrientLine = nextLine.lowercase().let { lower ->
                        lower.contains("energy") || lower.contains("protein") ||
                        lower.contains("fat") || lower.contains("carb") ||
                        lower.contains("sodium") || lower.contains("nutrition")
                    }
                    if (isNutrientLine) break
                    
                    ingredientLines.add(nextLine)
                }
                
                if (ingredientLines.isNotEmpty()) {
                    return ingredientLines.joinToString(" ")
                }
            }
        }
        
        return null
    }
    
    data class ParseResult(
        val nutrients: NutrientInfo,
        val ingredientsText: String?
    )
}
