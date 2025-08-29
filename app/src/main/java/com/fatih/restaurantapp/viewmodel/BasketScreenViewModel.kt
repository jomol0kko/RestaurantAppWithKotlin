package com.fatih.restaurantapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fatih.restaurantapp.db.BasketMeal
import com.fatih.restaurantapp.repository.FoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BasketScreenUiState(
    val meals: List<BasketMeal> = emptyList(),
    val totalPrice: Double? = 0.0,
    val errorMessage: String? = null
)

@HiltViewModel
class BasketScreenViewModel @Inject constructor(
    private val repository: FoodRepository,

): ViewModel(){
    private val _uiState = MutableStateFlow(BasketScreenUiState())
    val uiState: StateFlow<BasketScreenUiState> = _uiState.asStateFlow()

    init {
        getMealsByBasket()
    }
    fun getMealsByBasket(){
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                errorMessage = null
            )

            try {
                repository.getMealsByBasket()
                    .onSuccess { meals ->
                        val totalPrice = calculateTotalPrice(meals)
                        _uiState.value = _uiState.value.copy(
                            meals = meals,
                            totalPrice = totalPrice
                        )

                    }
                    .onFailure { error ->
                        _uiState.value = _uiState.value.copy(
                            errorMessage = error.message ?: "Bilinmeyen hata oluştu"
                        )
                    }
            } catch (e: Exception){
                _uiState.value = _uiState.value.copy(
                    meals = emptyList(),
                    totalPrice = 0.0,
                    errorMessage = "Beklenmeyen hata: ${e.message}",
                )
            }
        }
    }

    private fun calculateTotalPrice(meals: List<BasketMeal>): Double{
        return meals.sumOf { it.price * it.quantity }
    }

    fun removeMealFromBasket(meal: BasketMeal) {
        viewModelScope.launch {
            try {
                repository.removeMealFromBasket(meal)
                    .onSuccess {
                        // Silme işlemi sonrası, basket listesi güncelleme
                        getMealsByBasket()
                    }
                    .onFailure { error ->
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Meal silinirken hata oluştu: ${error.message}"
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Meal silinirken hata oluştu: ${e.message}"
                )
            }
        }
    }

    fun increaseMealQuantity(basketMeal: BasketMeal) {
        viewModelScope.launch {
            repository.increaseMealQuantity(basketMeal)
                .onSuccess {
                    getMealsByBasket()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Miktar arttırılırken hata oluştu: ${error.message}"
                    )
                }
        }
    }

    fun decreaseMealQuantity(basketMeal: BasketMeal) {
        viewModelScope.launch {
            repository.decreaseMealQuantity(basketMeal)
                .onSuccess { getMealsByBasket() }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Miktar azaltılırken hata oluştu: ${error.message}"
                    )
                }
        }
    }

    fun deleteAllMealByBasket(){
        viewModelScope.launch {
            repository.deleteAllMealByBasket()
                .onSuccess {
                    println("DEBUG: Sipariş verildi!, sepetteki ürünler silindi!")
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Sepete silinirken hata oluştu: ${error.message}"
                    )
                }
        }
    }

    fun onRetry(){
        getMealsByBasket()
    }
}