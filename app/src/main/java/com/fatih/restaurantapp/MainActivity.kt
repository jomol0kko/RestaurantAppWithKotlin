package com.fatih.restaurantapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.fatih.restaurantapp.navigation.RestaurantNavGraph
import com.fatih.restaurantapp.ui.theme.RestaurantAppTheme
import com.fatih.restaurantapp.ui.view.FoodCardListScreen
import dagger.hilt.android.AndroidEntryPoint
import com.fatih.restaurantapp.util.BottomNavDestination

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalSharedTransitionApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RestaurantApp()
        }
    }
}

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
private fun RestaurantApp(){
    RestaurantAppTheme {
        val navController = rememberNavController()
        var selectedDestination by rememberSaveable { mutableIntStateOf(0) }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                    BottomNavDestination.entries.forEachIndexed { index, destination ->
                        NavigationBarItem(
                            selected = selectedDestination == index,
                            onClick = {
                                navController.navigate(route = destination.route)
                                selectedDestination = index
                            },
                            icon = {
                                Icon(
                                    destination.icon,
                                    contentDescription = destination.contentDescription
                                )
                            },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        ){ paddingValues ->
            SharedTransitionLayout {
                RestaurantNavGraph(
                    navController = navController,
                    modifier = Modifier.padding(paddingValues),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    RestaurantAppTheme {
        FoodCardListScreen (onFoodClick = {})
    }
}