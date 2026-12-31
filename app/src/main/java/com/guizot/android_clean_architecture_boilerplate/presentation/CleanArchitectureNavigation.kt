package com.guizot.android_clean_architecture_boilerplate.presentation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubDetailScreen
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubDetailViewModel
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubFavoriteScreen
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubFavoriteViewModel
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubScreen
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubViewModel
import com.guizot.android_clean_architecture_boilerplate.presentation.home.HomeScreen
import com.guizot.android_clean_architecture_boilerplate.presentation.setting.SettingScreen
import com.guizot.android_clean_architecture_boilerplate.presentation.setting.SettingsViewModel
import kotlinx.serialization.Serializable

@Composable
fun CleanArchitectureNavigation(
    navHostController: NavHostController,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier,
) {
    NavHost(
        navController = navHostController,
        startDestination = Home,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { fadeOut() },
        modifier = modifier,
    ) {
        composable<Home> {
            HomeScreen(
                onClickGithub = { navHostController.navigate(GithubList) },
            )
        }
        composable<Setting> {
            val viewModel = hiltViewModel<SettingsViewModel>()
            SettingScreen(viewModel = viewModel)
        }

        composable<GithubList> {
            val viewModel = hiltViewModel<GithubViewModel>()
            GithubScreen(
                viewModel = viewModel,
                onClickItem = { username ->
                    if (!username.isNullOrBlank()) {
                        navHostController.navigate(GithubDetail(username = username))
                    }
                },
            )
        }
        composable<GithubDetail>(
            deepLinks = listOf(
                navDeepLink<GithubDetail>(basePath = "app://cleanarch/github-detail"),
            ),
        ) {
            val viewModel = hiltViewModel<GithubDetailViewModel>()
            GithubDetailScreen(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                onNavigateBack = { navHostController.popBackStack() },
            )
        }
        composable<GithubFavorite> {
            val viewModel = hiltViewModel<GithubFavoriteViewModel>()
            GithubFavoriteScreen(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                onClickItem = { username ->
                    if (username.isNotBlank()) {
                        navHostController.navigate(GithubDetail(username = username))
                    }
                },
            )
        }
    }
}

@Serializable
data object Home {
    const val ROUTE = "Home"
}

@Serializable
data object Setting {
    const val ROUTE = "Setting"
}

@Serializable
data object GithubList {
    const val ROUTE = "GithubList"
}

@Serializable
data class GithubDetail(val username: String?) {
    companion object {
        const val ROUTE = "GithubDetail"
    }
}

@Serializable
data object GithubFavorite {
    const val ROUTE = "GithubFavorite"
}
