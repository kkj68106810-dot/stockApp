package com.stockapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.stockapp.domain.ColorConvention

data class ChangeColors(
    val up: Color,
    val down: Color,
    val flat: Color = NeutralChange,
) {
    fun forChange(value: Double): Color = when {
        value > 0 -> up
        value < 0 -> down
        else -> flat
    }
}

val LocalChangeColors = staticCompositionLocalOf {
    ChangeColors(up = KoreanUp, down = KoreanDown)
}

private val DarkScheme = darkColorScheme(
    primary = Accent,
    onPrimary = TextPrimary,
    background = Obsidian,
    onBackground = TextPrimary,
    surface = Graphite,
    onSurface = TextPrimary,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = TextSecondary,
    outline = Hairline,
    error = KoreanUp,
)

@Composable
fun StockAppTheme(
    convention: ColorConvention = ColorConvention.KOREAN,
    content: @Composable () -> Unit,
) {
    val changeColors = when (convention) {
        ColorConvention.KOREAN -> ChangeColors(up = KoreanUp, down = KoreanDown)
        ColorConvention.US -> ChangeColors(up = UsUp, down = UsDown)
    }
    CompositionLocalProvider(LocalChangeColors provides changeColors) {
        MaterialTheme(
            colorScheme = DarkScheme,
            typography = StockTypography,
            content = content,
        )
    }
}
