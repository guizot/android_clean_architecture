package com.guizot.android_clean_architecture_boilerplate.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubList
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubViewModel

@Composable
fun HomeActions(
    navController: NavHostController,
) {
    IconButton(onClick = { navController.navigate(Setting) }) {
        Icon(
            imageVector = Icons.Filled.Settings,
            contentDescription = "Settings",
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun GithubActions(
    backStackEntry: NavBackStackEntry,
    navController: NavHostController,
) {
    val viewModel = hiltViewModel<GithubViewModel>(backStackEntry)
    val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()

    if (!isSearchActive) {
        IconButton(onClick = { navController.navigate(GithubFavorite) }) {
            Icon(
                imageVector = Icons.Filled.FavoriteBorder,
                contentDescription = "Open favorite GitHub users",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
    IconButton(onClick = { viewModel.onEvent(GithubList.Event.ToggleSearch) }) {
        Icon(
            imageVector = if (isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
            contentDescription = if (isSearchActive) "Close search" else "Search GitHub users",
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
