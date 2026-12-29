package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarsYarLightColorScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = PureWhite,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = OnPurpleContainer,
    secondary = SelectedRed,
    onSecondary = PureWhite,
    secondaryContainer = SelectedRedContainer,
    onSecondaryContainer = SelectedRedDark,
    tertiary = TealScience,
    onTertiary = PureWhite,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = InkPrimary,
    background = SoftLavenderBg,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceLavender,
    onSurfaceVariant = InkSecondary,
    outline = PurpleBorder,
    outlineVariant = OutlineSubtle,
    error = SelectedRed,
    onError = PureWhite,
    errorContainer = SelectedRedContainer,
    onErrorContainer = SelectedRedDark,
)

private val DarsYarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DarsYarTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = DarsYarLightColorScheme,
            typography = DarsYarTypography,
            shapes = DarsYarShapes,
            content = content,
        )
    }
}
