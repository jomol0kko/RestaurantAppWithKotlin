package com.fatih.restaurantapp.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.fatih.restaurantapp.ui.components.EmptyScreen
import com.fatih.restaurantapp.ui.components.ErrorScreen
import com.fatih.restaurantapp.ui.components.MealCard
import com.fatih.restaurantapp.viewmodel.BasketScreenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketScreen(
    onBackClick: () -> Unit,
    onPaymentClick: () -> Unit,
    viewModel: BasketScreenViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsState()
    var selectedIndex by remember { mutableIntStateOf(0) }
    val options = listOf("Kasada", "Online")


    LaunchedEffect(Unit) {
        println("DEBUG: BasketScreen açıldı, veri yükleniyor...")
        viewModel.getMealsByBasket()
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sepet") },
                navigationIcon =
                    {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                        }
                    },
                actions = {
                    SingleChoiceSegmentedButtonRow {
                        options.forEachIndexed { index, label ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                                onClick = { selectedIndex = index },
                                selected = index == selectedIndex,
                                label = { Text(label) }
                            )
                        }
                    }
                }
            )


        },
        bottomBar = {
            var expanded by remember { mutableStateOf(false) }
            val tableList = listOf("Seçiniz") + (1..20).map { "$it" }
            var tableIndex by remember { mutableIntStateOf(0) }

            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Masa No:", style = MaterialTheme.typography.titleMedium)
                            Box {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable{ expanded = !expanded}
                                ){
                                    Text(
                                        text = "Masa ${tableList[tableIndex]}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Icon(
                                        Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Masa seç",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                                DropdownMenu(
                                    modifier = Modifier
                                        .height(240.dp)
                                        .width(140.dp),
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    tableList.forEachIndexed { index, table ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = table,
                                                    fontWeight = if (index == tableIndex)
                                                        FontWeight.Bold
                                                    else
                                                        FontWeight.Normal,
                                                    color = if (index == tableIndex)
                                                        MaterialTheme.colorScheme.primary
                                                    else
                                                        MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                tableIndex = index
                                                expanded = false
                                                println("DEBUG: Masa ${tableList[index]} seçildi")
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Ara Toplam:")
                        Text("${uiState.totalPrice}₺")
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = DividerDefaults.Thickness,
                        color = DividerDefaults.color
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Toplam:",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${uiState.totalPrice}₺",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if(uiState.meals.isNotEmpty() && tableIndex != 0){
                        Button(
                            onClick = {
                                onPaymentClick()
                                viewModel.deleteAllMealByBasket()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text("Sipariş Ver", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    ){ paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ){
            when {
                uiState.errorMessage != null -> {
                    ErrorScreen(uiState.errorMessage!!, onRetry = { viewModel.onRetry() }, modifier = Modifier)
                }

                uiState.meals.isEmpty() -> {
                    EmptyScreen()
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ){
                        items(uiState.meals){ meals ->
                            MealCard(meals, onRemoveClick = { viewModel.removeMealFromBasket(meals)}, onIncreaseClick = {viewModel.increaseMealQuantity(meals)}, onDecreaseClick = {viewModel.decreaseMealQuantity(meals)})
                        }
                    }
                }
            }
        }
    }
}