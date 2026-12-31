package com.guizot.android_clean_architecture_boilerplate.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleanArchitectureAppBar(navHostController: NavHostController) {
    val currentBackStackEntry by navHostController.currentBackStackEntryAsState()
    val previousBackStackEntry = navHostController.previousBackStackEntry
    val currentDestination = currentBackStackEntry?.destination?.route

    Column {
        TopAppBar(
            title = {
                Text(
                    text = getTitle(currentDestination),
                    fontWeight = FontWeight.SemiBold,
                )
            },
            navigationIcon = {
                if (previousBackStackEntry != null) {
                    IconButton(onClick = { navHostController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            },
            actions = { GetActions(currentBackStackEntry, navHostController) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                scrolledContainerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                actionIconContentColor = MaterialTheme.colorScheme.onSurface,
            ),
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
fun GetActions(
    currentBackStackEntry: NavBackStackEntry?,
    navController: NavHostController,
) {
    val route = currentBackStackEntry?.destination?.route
    val destination = route?.substringBefore("/")?.substringBefore("?")?.substringAfterLast(".")
    when (destination) {
        Home.ROUTE -> HomeActions(navController)
        GithubList.ROUTE -> GithubActions(currentBackStackEntry, navController)
        else -> Unit
    }
}

fun getTitle(route: String?): String {
    val destination = route?.substringBefore("/")?.substringBefore("?")?.substringAfterLast(".")
    return when (destination) {
        Home.ROUTE -> "Android Arch"
        Setting.ROUTE -> "Settings"
        GithubList.ROUTE -> "GitHub List"
        GithubDetail.ROUTE -> "GitHub Detail"
        GithubFavorite.ROUTE -> "GitHub Favorites"
        else -> "Clean Architecture"
    }
}
