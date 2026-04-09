package com.handylab.ruto.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─── Ruto 전용 컬러 스킴 ───────────────────────────────────────────────────────

private val RutoLightColorScheme = lightColorScheme(
    primary = WarmBrown500,          // 버튼, 활성 아이콘
    onPrimary = Color.White,
    primaryContainer = LightBlueGreyContainer,
    onPrimaryContainer = WarmBrown500,
    secondary = WarmBrown400,
    onSecondary = Color.White,
    secondaryContainer = Cream200,
    onSecondaryContainer = WarmBrown500,
    tertiary = LightBlueGrey,
    onTertiary = Color.White,
    background = Cream100,
    onBackground = WarmBrown500,
    surface = Cream100,
    onSurface = WarmBrown500,
    surfaceVariant = Cream200,
    onSurfaceVariant = WarmGrey400,
    outline = WarmGrey200,
    outlineVariant = WarmGrey200,
    error = Color(0xFFB00020),
    onError = Color.White,
)

private val RutoDarkColorScheme = darkColorScheme(
    primary = DarkWarmBrown,
    onPrimary = DarkSurface,
    primaryContainer = Color(0xFF3A3228),
    onPrimaryContainer = DarkWarmBrown,
    secondary = WarmGrey400,
    onSecondary = DarkSurface,
    secondaryContainer = Color(0xFF2A2420),
    onSecondaryContainer = DarkOnSurface,
    tertiary = LightBlueGrey,
    onTertiary = DarkSurface,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkCardSurface,
    onSurfaceVariant = WarmGrey400,
    outline = Color(0xFF3A3228),
    outlineVariant = Color(0xFF3A3228),
    error = Color(0xFFCF6679),
    onError = DarkSurface,
)

@Composable
fun RutoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,   // Material You 비활성화 — Ruto 팔레트 유지
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RutoDarkColorScheme else RutoLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // 시스템 바를 투명하게 하여 엣지투엣지 적용
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
