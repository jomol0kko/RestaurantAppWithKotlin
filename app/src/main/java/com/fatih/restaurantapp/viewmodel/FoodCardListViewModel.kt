package com.fatih.restaurantapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fatih.restaurantapp.model.FoodCategory
import com.fatih.restaurantapp.repository.FoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FoodCardListUiState(
    val categories: List<FoodCategory> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
@HiltViewModel
class FoodCardListViewModel @Inject constructor(
    private val repository: FoodRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(FoodCardListUiState())
    val uiState: StateFlow<FoodCardListUiState> = _uiState.asStateFlow()

    init {
        loadFoodCategories()
    }
    private fun loadFoodCategories(){
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
            )

            try {
                repository.getCategories()
                    .onSuccess { categories ->
                        _uiState.value = _uiState.value.copy(
                            categories = categories,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    .onFailure { error ->
                        _uiState.value = _uiState.value.copy(
                            categories = emptyList(),
                            isLoading = false,
                            errorMessage = error.message ?: "Bilinmeyen hata oluştu"
                        )
                    }
            } catch (e: Exception){
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Beklenmeyen hata: ${e.message}",
                    categories = emptyList()
                )
            }
        }
    }

    fun onRetry() {
        loadFoodCategories()
    }
}