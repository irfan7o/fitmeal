package com.fitmeal.app.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitmeal.app.data.repository.ProductRepository
import com.fitmeal.app.data.repository.UserProfileRepository
import com.fitmeal.app.domain.engine.HealthEngine
import com.fitmeal.app.domain.model.ScannedProduct
import com.fitmeal.app.domain.parser.NutritionParser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ScanResultViewModel(
    private val productRepository: ProductRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {
    
    private val nutritionParser = NutritionParser()
    private val healthEngine = HealthEngine()
    
    private val _currentProduct = MutableStateFlow<ScannedProduct?>(null)
    val currentProduct: StateFlow<ScannedProduct?> = _currentProduct.asStateFlow()
    
    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()
    
    fun processBarcode(barcodeValue: String, barcodeFormat: String) {
        viewModelScope.launch {
            val userProfile = userProfileRepository.userProfile.first()
            
            // For barcode-only scan, create minimal product
            val product = ScannedProduct(
                barcodeValue = barcodeValue,
                barcodeFormat = barcodeFormat,
                summary = "Barcode: $barcodeValue"
            )
            
            _currentProduct.value = product
        }
    }
    
    fun processOcrText(ocrText: String, barcodeValue: String? = null, barcodeFormat: String? = null) {
        viewModelScope.launch {
            val userProfile = userProfileRepository.userProfile.first()
            
            // Parse nutrition and ingredients
            val parseResult = nutritionParser.parse(ocrText)
            
            // Analyze with health engine
            val analysis = healthEngine.analyzeProduct(
                nutrients = parseResult.nutrients,
                ingredientsText = parseResult.ingredientsText,
                userProfile = userProfile
            )
            
            // Create product
            val product = ScannedProduct(
                barcodeValue = barcodeValue,
                barcodeFormat = barcodeFormat,
                ocrText = ocrText,
                ingredientsText = parseResult.ingredientsText,
                nutrients = parseResult.nutrients,
                summary = analysis.summary,
                healthFlags = analysis.healthFlags,
                recommendations = analysis.recommendations
            )
            
            _currentProduct.value = product
        }
    }
    
    fun saveProduct() {
        viewModelScope.launch {
            _saveState.value = SaveState.Saving
            
            val product = _currentProduct.value
            if (product != null) {
                try {
                    productRepository.saveProduct(product)
                    _saveState.value = SaveState.Saved
                } catch (e: Exception) {
                    _saveState.value = SaveState.Error(e.message ?: "Failed to save")
                }
            }
        }
    }
    
    fun resetSaveState() {
        _saveState.value = SaveState.Idle
    }
}

sealed class SaveState {
    object Idle : SaveState()
    object Saving : SaveState()
    object Saved : SaveState()
    data class Error(val message: String) : SaveState()
}
