package com.guizot.android_clean_architecture_boilerplate.presentation.setting.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.*

@Composable
fun AccentSwatchRow(
    selectedId: Int?,
    enabled: Boolean = true,
    isDark: Boolean,
    onSelected: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AccentOption.defaultOptions().forEach { opt ->
            val isSelected = selectedId == opt.id
            val swatchColor = if (isDark) opt.darkColor else opt.lightColor
            val checkTint = if (isDark) opt.onDarkColor else opt.onLightColor
            val borderColor = if (isSelected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.outline
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = borderColor,
                        shape = CircleShape,
                    )
                    .clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = { onSelected(opt.id) },
                    )
                    .padding(2.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "${opt.label} selected",
                        tint = checkTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

data class AccentOption(
    val id: Int,
    val label: String,
    val lightColor: Color,
    val onLightColor: Color,
    val lightContainerColor: Color,
    val darkColor: Color,
    val onDarkColor: Color,
    val darkContainerColor: Color,
    val value: AppAccent,
) {
    companion object {
        fun defaultOptions(): List<AccentOption> = listOf(
            AccentOption(
                id = 0,
                label = "Zinc",
                lightColor = Zinc900,
                onLightColor = Zinc50,
                lightContainerColor = Zinc200,
                darkColor = Zinc50,
                onDarkColor = Zinc900,
                darkContainerColor = Zinc800,
                value = AppAccent.ZINC,
            ),
            AccentOption(
                id = 1,
                label = "Blue",
                lightColor = BlueLightPrimary,
                onLightColor = PureWhite,
                lightContainerColor = BlueLightContainer,
                darkColor = BlueDarkPrimary,
                onDarkColor = Zinc950,
                darkContainerColor = BlueDarkContainer,
                value = AppAccent.BLUE,
            ),
            AccentOption(
                id = 2,
                label = "Green",
                lightColor = GreenLightPrimary,
                onLightColor = PureWhite,
                lightContainerColor = GreenLightContainer,
                darkColor = GreenDarkPrimary,
                onDarkColor = Zinc950,
                darkContainerColor = GreenDarkContainer,
                value = AppAccent.GREEN,
            ),
            AccentOption(
                id = 3,
                label = "Purple",
                lightColor = PurpleLightPrimary,
                onLightColor = PureWhite,
                lightContainerColor = PurpleLightContainer,
                darkColor = PurpleDarkPrimary,
                onDarkColor = Zinc950,
                darkContainerColor = PurpleDarkContainer,
                value = AppAccent.PURPLE,
            ),
            AccentOption(
                id = 4,
                label = "Amber",
                lightColor = AmberLightPrimary,
                onLightColor = PureWhite,
                lightContainerColor = AmberLightContainer,
                darkColor = AmberDarkPrimary,
                onDarkColor = Zinc950,
                darkContainerColor = AmberDarkContainer,
                value = AppAccent.AMBER,
            ),
            AccentOption(
                id = 5,
                label = "Red",
                lightColor = RedLightPrimary,
                onLightColor = PureWhite,
                lightContainerColor = RedLightContainer,
                darkColor = RedDarkPrimary,
                onDarkColor = Zinc950,
                darkContainerColor = RedDarkContainer,
                value = AppAccent.RED,
            ),
        )
    }
}
