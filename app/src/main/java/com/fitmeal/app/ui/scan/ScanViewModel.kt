package com.fitmeal.app.ui.scan

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitmeal.app.domain.scanner.BarcodeScanner
import com.fitmeal.app.domain.scanner.OcrScanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScanViewModel : ViewModel() {
    
    private val barcodeScanner = BarcodeScanner()
    private val ocrScanner = OcrScanner()
    
    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()
    
    private val _scanMode = MutableStateFlow(ScanMode.BARCODE)
    val scanMode: StateFlow<ScanMode> = _scanMode.asStateFlow()
    
    fun setScanMode(mode: ScanMode) {
        _scanMode.value = mode
        _uiState.value = ScanUiState.Idle
    }
    
    fun scanBarcode(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = ScanUiState.Processing
            
            val result = barcodeScanner.scanBarcode(bitmap)
            
            _uiState.value = if (result != null) {
                ScanUiState.BarcodeDetected(result.value, result.format)
            } else {
                ScanUiState.Error("No barcode detected")
            }
        }
    }
    
    fun scanLabel(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = ScanUiState.Processing
            
            val text = ocrScanner.scanText(bitmap)
            
            _uiState.value = if (text.isNotBlank()) {
                ScanUiState.OcrCompleted(text)
            } else {
                ScanUiState.Error("No text detected")
            }
        }
    }
    
    fun useSampleBarcode() {
        _uiState.value = ScanUiState.BarcodeDetected("8999999999999", "EAN_13")
    }
    
    fun useSampleLabel() {
        val sampleText = """
            NUTRITION FACTS
            Per Serving (30g)
            
            Energy: 120 kcal
            Protein: 3 g
            Total Fat: 4.5 g
            Saturated Fat: 2 g
            Carbohydrate: 18 g
            Sugar: 12 g
            Sodium: 450 mg
            
            Ingredients: Wheat flour, sugar, vegetable oil, milk powder, cocoa powder, salt, raising agents
        """.trimIndent()
        
        _uiState.value = ScanUiState.OcrCompleted(sampleText)
    }
    
    fun resetState() {
        _uiState.value = ScanUiState.Idle
    }
    
    override fun onCleared() {
        super.onCleared()
        barcodeScanner.close()
        ocrScanner.close()
    }
}

enum class ScanMode {
    BARCODE,
    LABEL
}

sealed class ScanUiState {
    object Idle : ScanUiState()
    object Processing : ScanUiState()
    data class BarcodeDetected(val value: String, val format: String) : ScanUiState()
    data class OcrCompleted(val text: String) : ScanUiState()
    data class Error(val message: String) : ScanUiState()
}
