package com.fatih.restaurantapp.ui.view

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.fatih.restaurantapp.model.MealWithPrice
import com.fatih.restaurantapp.ui.components.EmptyScreen
import com.fatih.restaurantapp.ui.components.ErrorScreen
import com.fatih.restaurantapp.ui.components.LoadingScreen
import com.fatih.restaurantapp.ui.components.MealCard
import com.fatih.restaurantapp.viewmodel.FoodDetailViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.FoodDetailScreen(
    foodName: String,
    onBasketClick: () -> Unit,
    onMealClick: (MealWithPrice) -> Unit,
    onBackClick: () -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: FoodDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val current = LocalContext.current
    // Veri çekme
    LaunchedEffect(foodName, uiState.toastMessage) {
        if(foodName.isNotEmpty() && uiState.meals.isEmpty()){
            viewModel.loadMealsByCategory(foodName)
        }
        if(uiState.toastMessage != null){
            Toast.makeText(current, uiState.toastMessage, Toast.LENGTH_SHORT).show()
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(foodName) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                   actions = {
                    IconButton(onClick = onBasketClick) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Sepet")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingScreen()
                }

                uiState.errorMessage != null -> {
                    ErrorScreen(uiState.errorMessage!!, onRetry = { viewModel.onRetry() }, modifier = Modifier)
                }

                uiState.meals.isEmpty() -> {
                    EmptyScreen(modifier = Modifier)
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.meals) { mealWithPrice ->
                            MealCard(mealWithPrice = mealWithPrice,
                                onBasketClick = {selectedMealWithPrice -> viewModel.addToBasket(selectedMealWithPrice)
                                },
                                onMealClick = { onMealClick(mealWithPrice)
                                },
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                        }
                    }
                }
            }
        }
    }
}