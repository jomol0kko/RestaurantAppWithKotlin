package com.fatih.restaurantapp.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.fatih.restaurantapp.db.BasketMeal
import com.fatih.restaurantapp.model.MealWithPrice


// FoodDetailScreen için MealCard
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.MealCard(
    mealWithPrice: MealWithPrice,
    onBasketClick: (MealWithPrice) -> Unit,
    onMealClick: () -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable{ onMealClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Yemek resmi
            AsyncImage(
                model = mealWithPrice.meal.strMealThumb,
                contentDescription = mealWithPrice.meal.strMeal,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .sharedElement(
                        // her image'nin görseli farklı olduğundan key = imageId(benzersiz olması), böylelikle aynı içerikler imageler arası geçiş olur
                        sharedContentState = rememberSharedContentState(key = "image-${mealWithPrice.meal.idMeal}"),
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Yemek bilgileri
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = mealWithPrice.meal.strMeal,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                }

                // Fiyat
                Text(
                    text = "${
                        String.format("%.2f", mealWithPrice.price)
                    } ${mealWithPrice.currency}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Sepete ekle butonu
            PressedButtonAnim(onBasketClick = { onBasketClick(mealWithPrice) })
        }
    }
}

// Basket'e ekleme butonu anim
@Composable
fun PressedButtonAnim(
    onBasketClick: () -> Unit
){
    val scale = remember { Animatable(1f) }
    // Card basılma durum kontrolü
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(isPressed) {
        if(isPressed){
            scale.animateTo(0.95f, tween(durationMillis = 80, easing = FastOutSlowInEasing))
        } else {
            // Basılı olmayan durumda kartı normale döndür
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 100)
            )
        }
    }

    Button(
        onClick = onBasketClick,
        modifier = Modifier
            .padding(4.dp)
            .size(35.dp)
            .scale(scale.value),
        shape = RoundedCornerShape(8.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 4.dp),
        contentPadding = PaddingValues(4.dp),
        interactionSource = interactionSource
    ){
        Icon(
            imageVector = Icons.Default.ShoppingCart,
            contentDescription = "Sepet",
            modifier = Modifier
                .size(18.dp)
                .align(Alignment.CenterVertically)
        )
    }
}

// BasketScreen için MealCard
@Composable
fun MealCard(
    basketMeal: BasketMeal,
    onRemoveClick: () -> Unit,
    onIncreaseClick: () -> Unit,
    onDecreaseClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp), // Biraz daha yüksek yaptık
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Yemek resmi
            AsyncImage(
                model = basketMeal.meal.strMealThumb,
                contentDescription = basketMeal.meal.strMeal,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Yemek bilgileri
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = basketMeal.meal.strMeal,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Birim fiyat
                    Text(
                        text = "Birim: ${String.format("%.2f", basketMeal.price)} ${basketMeal.currency ?: "₺"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Miktar kontrolü
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Azalt butonu
                    IconButton(
                        onClick = onDecreaseClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text(
                            text = "−", // Minus simgesi
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Miktar
                    Text(
                        text = "${basketMeal.quantity}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(32.dp)
                    )

                    // Artır butonu
                    IconButton(
                        onClick = onIncreaseClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Artır",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Toplam fiyat
                Text(
                    text = "Toplam: ${String.format("%.2f", basketMeal.price * basketMeal.quantity)} ${basketMeal.currency ?: "₺"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Sepetten çıkar butonu
            IconButton(
                onClick = onRemoveClick,
                modifier = Modifier
                    .align(Alignment.Top)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Sil",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}