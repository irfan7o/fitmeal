package com.fitmeal.app.ui.food

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitmeal.app.R
import com.fitmeal.app.data.local.FitMealDatabase
import com.fitmeal.app.data.repository.MealPlanRepository
import com.fitmeal.app.data.repository.ProductRepository
import com.fitmeal.app.domain.model.MealType
import com.fitmeal.app.domain.model.ScannedProduct
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScreen() {
    val context = LocalContext.current
    val database = remember { FitMealDatabase.getInstance(context) }
    val mealPlanRepository = remember { MealPlanRepository(database.mealPlanDao()) }
    val productRepository = remember { ProductRepository(database.scannedProductDao()) }
    
    val viewModel: FoodViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return FoodViewModel(mealPlanRepository, productRepository) as T
            }
        }
    )
    
    val meals by viewModel.meals.collectAsState()
    val savedProducts by viewModel.savedProducts.collectAsState()
    val showAddDialog by viewModel.showAddDialog.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.food_title)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Date header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.food_today),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            // Meal sections
            MealSection(
                mealType = MealType.BREAKFAST,
                viewModel = viewModel,
                meals = meals
            )
            
            MealSection(
                mealType = MealType.LUNCH,
                viewModel = viewModel,
                meals = meals
            )
            
            MealSection(
                mealType = MealType.DINNER,
                viewModel = viewModel,
                meals = meals
            )
            
            MealSection(
                mealType = MealType.SNACK,
                viewModel = viewModel,
                meals = meals
            )
        }
    }
    
    // Add meal dialog
    showAddDialog?.let { mealType ->
        AddMealDialog(
            mealType = mealType,
            products = savedProducts,
            onDismiss = { viewModel.hideAddMealDialog() },
            onProductSelected = { productId ->
                viewModel.addMeal(mealType, productId)
            }
        )
    }
}

@Composable
private fun MealSection(
    mealType: MealType,
    viewModel: FoodViewModel,
    meals: List<com.fitmeal.app.domain.model.MealPlanItem>
) {
    val mealItems = meals.filter { it.mealType == mealType }
    val scope = rememberCoroutineScope()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mealType.toDisplayString(),
                    style = MaterialTheme.typography.titleMedium
                )
                
                IconButton(onClick = { viewModel.showAddMealDialog(mealType) }) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_meal))
                }
            }
            
            if (mealItems.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_meals),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                mealItems.forEach { meal ->
                    var product by remember { mutableStateOf<ScannedProduct?>(null) }
                    
                    LaunchedEffect(meal.productId) {
                        product = viewModel.getProductById(meal.productId)
                    }
                    
                    product?.let { prod ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.barcodeValue ?: "Product",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = prod.summary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            
                            IconButton(onClick = {
                                scope.launch {
                                    viewModel.deleteMeal(meal)
                                }
                            }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddMealDialog(
    mealType: MealType,
    products: List<ScannedProduct>,
    onDismiss: () -> Unit,
    onProductSelected: (Long) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_product)) },
        text = {
            if (products.isEmpty()) {
                Text(stringResource(R.string.no_products_saved))
            } else {
                LazyColumn {
                    items(products) { product ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onProductSelected(product.id)
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = product.barcodeValue ?: "Product #${product.id}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = product.summary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun MealType.toDisplayString(): String {
    return when (this) {
        MealType.BREAKFAST -> stringResource(R.string.meal_breakfast)
        MealType.LUNCH -> stringResource(R.string.meal_lunch)
        MealType.DINNER -> stringResource(R.string.meal_dinner)
        MealType.SNACK -> stringResource(R.string.meal_snack)
    }
}
