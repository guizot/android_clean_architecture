package com.guizot.android_clean_architecture_boilerplate.core.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat
import com.guizot.android_clean_architecture_boilerplate.presentation.setting.composable.AccentOption

@Composable
fun AndroidCleanArchitectureBoilerplateTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    appAccent: AppAccent = AppAccent.ZINC,
    appFont: AppFont = AppFont.DEFAULT,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorAccent = AccentOption.defaultOptions()
        .firstOrNull { it.value == appAccent }
        ?: AccentOption.defaultOptions().first()

    val isDark = when (appTheme) {
        AppTheme.LIGHT  -> false
        AppTheme.DARK   -> true
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> darkColorScheme(
            primary = colorAccent.darkColor,
            onPrimary = colorAccent.onDarkColor,
            primaryContainer = colorAccent.darkContainerColor,
            onPrimaryContainer = Zinc50,
            secondary = Zinc300,
            onSecondary = Zinc900,
            secondaryContainer = Zinc800,
            onSecondaryContainer = Zinc100,
            tertiary = Zinc400,
            onTertiary = Zinc950,
            background = Zinc950,
            onBackground = Zinc50,
            surface = Zinc900,
            onSurface = Zinc50,
            surfaceVariant = Zinc800,
            onSurfaceVariant = Zinc400,
            surfaceContainerLowest = Zinc950,
            surfaceContainerLow = Zinc900,
            surfaceContainer = Zinc900,
            surfaceContainerHigh = Zinc800,
            surfaceContainerHighest = Zinc700,
            outline = Zinc700,
            outlineVariant = Zinc800,
            inverseSurface = Zinc100,
            inverseOnSurface = Zinc900,
            inversePrimary = Zinc900,
            error = Red400,
            onError = Zinc950,
            errorContainer = Red950,
            onErrorContainer = Red100,
        )
        else -> lightColorScheme(
            primary = colorAccent.lightColor,
            onPrimary = colorAccent.onLightColor,
            primaryContainer = colorAccent.lightContainerColor,
            onPrimaryContainer = Zinc950,
            secondary = Zinc700,
            onSecondary = Zinc50,
            secondaryContainer = Zinc100,
            onSecondaryContainer = Zinc900,
            tertiary = Zinc600,
            onTertiary = PureWhite,
            background = Zinc50,
            onBackground = Zinc950,
            surface = PureWhite,
            onSurface = Zinc950,
            surfaceVariant = Zinc100,
            onSurfaceVariant = Zinc500,
            surfaceContainerLowest = PureWhite,
            surfaceContainerLow = Zinc50,
            surfaceContainer = Zinc100,
            surfaceContainerHigh = Zinc100,
            surfaceContainerHighest = Zinc200,
            outline = Zinc300,
            outlineVariant = Zinc200,
            inverseSurface = Zinc900,
            inverseOnSurface = Zinc50,
            inversePrimary = Zinc50,
            error = Red600,
            onError = PureWhite,
            errorContainer = Red100,
            onErrorContainer = Red600,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    val fontFamily = remember(appFont) {
        when (appFont) {
            AppFont.DEFAULT    -> FontFamily.Default
            AppFont.SANS_SERIF -> FontFamily.SansSerif
            AppFont.SERIF      -> FontFamily.Serif
            AppFont.MONOSPACE  -> FontFamily.Monospace
        }
    }

    val typography = remember(fontFamily) { typographyFor(fontFamily) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content,
    )
}
