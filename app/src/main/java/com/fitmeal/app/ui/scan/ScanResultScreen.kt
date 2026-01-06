package com.fitmeal.app.ui.scan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitmeal.app.R
import com.fitmeal.app.data.local.FitMealDatabase
import com.fitmeal.app.data.preferences.UserProfileDataStore
import com.fitmeal.app.data.repository.ProductRepository
import com.fitmeal.app.data.repository.UserProfileRepository
import com.fitmeal.app.domain.model.HealthFlag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultScreen(
    barcodeValue: String?,
    barcodeFormat: String?,
    ocrText: String?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val database = remember { FitMealDatabase.getInstance(context) }
    val productRepository = remember { ProductRepository(database.scannedProductDao()) }
    val userProfileRepository = remember { UserProfileRepository(UserProfileDataStore(context)) }
    
    val viewModel: ScanResultViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ScanResultViewModel(productRepository, userProfileRepository) as T
            }
        }
    )
    
    val product by viewModel.currentProduct.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    
    LaunchedEffect(Unit) {
        when {
            ocrText != null -> viewModel.processOcrText(ocrText, barcodeValue, barcodeFormat)
            barcodeValue != null -> viewModel.processBarcode(barcodeValue, barcodeFormat ?: "")
        }
    }
    
    LaunchedEffect(saveState) {
        if (saveState is SaveState.Saved) {
            kotlinx.coroutines.delay(1000)
            onNavigateBack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.result_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        product?.let { prod ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Summary Card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.result_summary),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = prod.summary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                
                // Barcode info
                if (prod.barcodeValue != null) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.barcode_detected, prod.barcodeValue),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (prod.barcodeFormat != null) {
                                Text(
                                    text = "Format: ${prod.barcodeFormat}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
                
                // Nutrients Card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.result_nutrients),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        NutrientRow(stringResource(R.string.nutrient_energy), prod.nutrients.energyKcal, "kcal")
                        NutrientRow(stringResource(R.string.nutrient_protein), prod.nutrients.proteinG, "g")
                        NutrientRow(stringResource(R.string.nutrient_total_fat), prod.nutrients.totalFatG, "g")
                        NutrientRow(stringResource(R.string.nutrient_saturated_fat), prod.nutrients.saturatedFatG, "g")
                        NutrientRow(stringResource(R.string.nutrient_carbohydrate), prod.nutrients.carbohydrateG, "g")
                        NutrientRow(stringResource(R.string.nutrient_sugar), prod.nutrients.sugarG, "g")
                        NutrientRow(stringResource(R.string.nutrient_sodium), prod.nutrients.sodiumMg, "mg")
                    }
                }
                
                // Ingredients Card
                if (prod.ingredientsText != null) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.result_ingredients),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = prod.ingredientsText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                
                // Health Flags
                if (prod.healthFlags.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.result_health_flags),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            prod.healthFlags.forEach { flag ->
                                Text(
                                    text = "• ${flag.toDisplayString()}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                
                // Recommendations
                if (prod.recommendations.isNotEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.result_recommendations),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            prod.recommendations.forEach { rec ->
                                Text(
                                    text = rec,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                
                // OCR Debug (collapsible)
                if (prod.ocrText != null) {
                    var expanded by remember { mutableStateOf(false) }
                    
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            TextButton(onClick = { expanded = !expanded }) {
                                Text(
                                    text = if (expanded) "▼ ${stringResource(R.string.result_ocr_text)}"
                                    else "▶ ${stringResource(R.string.result_ocr_text)}"
                                )
                            }
                            
                            if (expanded) {
                                Text(
                                    text = prod.ocrText,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
                
                // Save button
                Button(
                    onClick = { viewModel.saveProduct() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = saveState !is SaveState.Saving
                ) {
                    when (saveState) {
                        is SaveState.Saving -> CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        is SaveState.Saved -> Text(stringResource(R.string.product_saved))
                        else -> Text(stringResource(R.string.save_product))
                    }
                }
            }
        }
    }
}

@Composable
private fun NutrientRow(name: String, value: Double?, unit: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = name, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = if (value != null) "$value $unit" else stringResource(R.string.nutrient_not_detected),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun HealthFlag.toDisplayString(): String {
    return when (this) {
        HealthFlag.HIGH_SUGAR -> stringResource(R.string.flag_high_sugar)
        HealthFlag.HIGH_SODIUM -> stringResource(R.string.flag_high_sodium)
        HealthFlag.HIGH_SAT_FAT -> stringResource(R.string.flag_high_sat_fat)
        HealthFlag.CONTAINS_ALLERGENS -> stringResource(R.string.flag_contains_allergens)
    }
}
