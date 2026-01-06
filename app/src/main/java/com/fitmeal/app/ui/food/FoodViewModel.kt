package com.fitmeal.app.ui.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitmeal.app.data.repository.MealPlanRepository
import com.fitmeal.app.data.repository.ProductRepository
import com.fitmeal.app.domain.model.MealPlanItem
import com.fitmeal.app.domain.model.MealType
import com.fitmeal.app.domain.model.ScannedProduct
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class FoodViewModel(
    private val mealPlanRepository: MealPlanRepository,
    private val productRepository: ProductRepository
) : ViewModel() {
    
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()
    
    val meals: StateFlow<List<MealPlanItem>> = _selectedDate
        .flatMapLatest { date ->
            mealPlanRepository.getMealsByDate(date)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val savedProducts: StateFlow<List<ScannedProduct>> = productRepository.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    private val _showAddDialog = MutableStateFlow<MealType?>(null)
    val showAddDialog: StateFlow<MealType?> = _showAddDialog.asStateFlow()
    
    fun getMealsByType(mealType: MealType): List<MealPlanItem> {
        return meals.value.filter { it.mealType == mealType }
    }
    
    fun showAddMealDialog(mealType: MealType) {
        _showAddDialog.value = mealType
    }
    
    fun hideAddMealDialog() {
        _showAddDialog.value = null
    }
    
    fun addMeal(mealType: MealType, productId: Long) {
        viewModelScope.launch {
            val meal = MealPlanItem(
                date = _selectedDate.value,
                mealType = mealType,
                productId = productId
            )
            mealPlanRepository.addMeal(meal)
            hideAddMealDialog()
        }
    }
    
    fun deleteMeal(meal: MealPlanItem) {
        viewModelScope.launch {
            mealPlanRepository.deleteMeal(meal)
        }
    }
    
    suspend fun getProductById(id: Long): ScannedProduct? {
        return productRepository.getProductById(id)
    }
}
