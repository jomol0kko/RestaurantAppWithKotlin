package com.fatih.restaurantapp.ui.view

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.fatih.restaurantapp.model.FoodCategory
import com.fatih.restaurantapp.ui.components.EmptyScreen
import com.fatih.restaurantapp.ui.components.ErrorScreen
import com.fatih.restaurantapp.ui.components.LoadingScreen
import com.fatih.restaurantapp.viewmodel.FoodCardListUiState
import com.fatih.restaurantapp.viewmodel.FoodCardListViewModel
@Composable
fun FoodCardListScreen(
    modifier: Modifier = Modifier,
    onFoodClick: (FoodCategory) -> Unit,
    viewModel: FoodCardListViewModel = hiltViewModel()
) {
    // ViewModel'daki state'i observe et
    val uiState by viewModel.uiState.collectAsState()

    when {
        uiState.isLoading -> {
            LoadingScreen()
        }

        uiState.errorMessage != null -> {
            ErrorScreen(uiState.errorMessage!!, onRetry = {viewModel.onRetry()}, modifier = modifier)
        }

        uiState.categories.isEmpty() -> {
            EmptyScreen()
        }
        else -> {
            AnimatedGridCards(onFoodClick = onFoodClick, uiState = uiState, modifier = modifier)
        }
    }
}
@Composable
fun AnimatedGridCards(
    onFoodClick: (FoodCategory) -> Unit,
    uiState: FoodCardListUiState,
    modifier: Modifier = Modifier
    ){
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        modifier = modifier.fillMaxSize()

    ) {
        items(uiState.categories.size) { index ->
            val category = uiState.categories[index]
            val scale = remember { Animatable(1f) }
            // Card basılma durum kontrolü
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            LaunchedEffect(isPressed) {
                if(isPressed){
                    scale.animateTo(0.95f, tween(durationMillis = 70, easing = FastOutSlowInEasing))
                } else {
                    // Basılı olmayan durumda kartı normale döndür
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 80)
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .scale(scale.value)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        onFoodClick(category)
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 12.dp
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.2f)
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AsyncImage(
                        model = category.strCategoryThumb,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.3f),
                                        Color.Black.copy(alpha = 0.7f)
                                    ),
                                    startY = 0f,
                                    endY = Float.POSITIVE_INFINITY
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                    )

                    // Content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = category.strCategory,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = category.strCategoryDescription.take(60) +
                                    if (category.strCategoryDescription.length > 60) "..." else "",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}