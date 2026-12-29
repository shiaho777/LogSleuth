package io.github.shiaho777.logsleuth.app.ui.theme

import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import android.view.Window
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.core.graphics.Insets
import androidx.core.view.WindowCompat

@Composable
internal fun SleuthSystemBars(window: Window) {
    val decor = window.decorView
    val colors = MaterialTheme.colorScheme
    val buttons = navigationButtonInsets()
    val lightSurface = colors.surface.luminance() > 0.5f
    val lightButtons = if (Build.VERSION.SDK_INT == Build.VERSION_CODES.VANILLA_ICE_CREAM && buttons != Insets.NONE) {
        !isSystemInDarkTheme()
    } else lightSurface
    SideEffect {
        WindowCompat.getInsetsController(window, decor).apply {
            isAppearanceLightStatusBars = lightSurface
            isAppearanceLightNavigationBars = lightButtons
        }
    }
    if (buttons != Insets.NONE) {
        val background = if (lightButtons == lightSurface) colors.surface else colors.inverseSurface
        DisposableEffect(decor, buttons, background) {
            val color = background.toArgb()
            val left = if (buttons.left > 0) ColorDrawable(color) else null
            val right = if (buttons.right > 0) ColorDrawable(color) else null
            val bottom = if (buttons.bottom > 0) ColorDrawable(color) else null
            fun updateBounds() {
                left?.setBounds(0, 0, buttons.left, decor.height)
                right?.setBounds(decor.width - buttons.right, 0, decor.width, decor.height)
                bottom?.setBounds(0, decor.height - buttons.bottom, decor.width, decor.height)
            }
            val layout = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> updateBounds() }
            val bars = listOfNotNull(left, right, bottom)
            updateBounds()
            bars.forEach(decor.overlay::add)
            decor.addOnLayoutChangeListener(layout)
            onDispose {
                decor.removeOnLayoutChangeListener(layout)
                bars.forEach(decor.overlay::remove)
            }
        }
    }
}

@Composable
private fun navigationButtonInsets(): Insets {
    val navigation = WindowInsets.navigationBars
    val buttons = WindowInsets.tappableElement
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    return Insets.of(
        minOf(navigation.getLeft(density, direction), buttons.getLeft(density, direction)),
        0,
        minOf(navigation.getRight(density, direction), buttons.getRight(density, direction)),
        minOf(navigation.getBottom(density), buttons.getBottom(density)),
    )
}
