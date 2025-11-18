package com.example.chumm.features.search.ui

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.chumm.features.search.ui.components.SearchBar
import java.time.LocalTime


@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SearchScreen(
    navController: NavController,
    searchController: NavController,
    sharedElement: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope
) {
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if (isDay) Color.White else Color.Black
    val itemColor = if (isDay) Color.Black else Color.White
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }


    Box(
        Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Column(
            Modifier
                .fillMaxSize()
        ) {
            SearchBar(
                navController = navController,
                searchQuery = searchQuery,
                onChangedSearch = { searchQuery = it },
                searchController = searchController,
                sharedElement = sharedElement,
                animatedContentScope = animatedContentScope,
                itemColor = itemColor

            )
        }

    }
}