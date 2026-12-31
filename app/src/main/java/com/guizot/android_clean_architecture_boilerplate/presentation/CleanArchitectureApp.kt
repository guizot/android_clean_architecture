package com.guizot.android_clean_architecture_boilerplate.presentation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.AndroidCleanArchitectureBoilerplateTheme
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.AppAccent
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.AppFont
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.AppTheme
import com.guizot.android_clean_architecture_boilerplate.domain.usecases.ThemeSettingsUseCase

@Composable
fun CleanArchitectureApp(
    themeSettingsUseCase: ThemeSettingsUseCase,
) {
    val appTheme by themeSettingsUseCase.observeTheme().collectAsStateWithLifecycle(initialValue = AppTheme.SYSTEM)
    val appAccent by themeSettingsUseCase.observeAccent().collectAsStateWithLifecycle(initialValue = AppAccent.ZINC)
    val appFont by themeSettingsUseCase.observeFont().collectAsStateWithLifecycle(initialValue = AppFont.DEFAULT)

    AndroidCleanArchitectureBoilerplateTheme(
        appTheme = appTheme,
        appAccent = appAccent,
        appFont = appFont,
    ) {
        val navHostController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val currentBackStackEntry by navHostController.currentBackStackEntryAsState()
        val currentDestination = currentBackStackEntry?.destination?.route
            ?.substringBefore("/")
            ?.substringBefore("?")
            ?.substringAfterLast(".")
        val showGlobalTopBar = currentDestination != GithubDetail.ROUTE

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (showGlobalTopBar) {
                    CleanArchitectureAppBar(navHostController)
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                )
            },
        ) { innerPadding ->
            CleanArchitectureNavigation(
                navHostController = navHostController,
                snackbarHostState = snackbarHostState,
                modifier = if (showGlobalTopBar) {
                    Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding())
                } else {
                    Modifier.fillMaxSize()
                },
            )
        }
    }
}
