@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")

package io.github.shiaho777.logsleuth.app.ui

import android.graphics.Bitmap
import android.widget.FrameLayout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import ui.feice.mochi.utils.gl.GlRenderer
import ui.feice.mochi.utils.gl.renderGlBlur

@SdkSuppress(minSdkVersion = 29)
class MochiSurfaceRebindTest {
    @Test
    fun captureKeepsDrawingFreshPixelsAcrossResizes() = withLayer { layer ->
        fun capture(width: Int, height: Int, color: Color) {
            layer.record(Density(1f), LayoutDirection.Ltr, IntSize(width, height)) {
                drawRect(color)
            }
            val image = checkNotNull(GlRenderer.frosted(layer, 2f, generation = 0, hardware = false))
            try {
                assertEquals(width, image.width)
                assertEquals(height, image.height)
                assertEquals(color.toArgb(), image.getPixel(width - 4, height - 4))
            } finally {
                image.recycle()
            }
        }
        capture(32, 32, Color.Red)
        capture(128, 32, Color.Green)
        capture(32, 128, Color.Blue)
        capture(24, 24, Color.White)
    }

    @Test
    fun hardwareFramesSurviveReuseAndRendererRestart() = withLayer { layer ->
        val frames = mutableListOf<Pair<Color, Bitmap>>()
        try {
            for (color in listOf(Color.Red, Color.Blue, Color.Green, Color.White, Color.Black)) {
                layer.record(Density(1f), LayoutDirection.Ltr, IntSize(64, 48)) {
                    drawRect(color)
                }
                val image = renderGlBlur(layer, 2f, 2f, 1f, TileMode.Mirror, hardwareOutput = true)
                frames.add(color to checkNotNull(image))
                if (color == Color.White) GlRenderer.release()
            }
            for ((color, frame) in frames) {
                assertEquals(Bitmap.Config.HARDWARE, frame.config)
                val pixels = checkNotNull(frame.copy(Bitmap.Config.ARGB_8888, false))
                try {
                    assertEquals(color.toArgb(), pixels.getPixel(32, 24))
                } finally {
                    pixels.recycle()
                }
            }
        } finally {
            frames.forEach { it.second.recycle() }
        }
    }

    private fun withLayer(test: (GraphicsLayer) -> Unit) = runBlocking(Dispatchers.Main) {
        val view = FrameLayout(InstrumentationRegistry.getInstrumentation().targetContext)
        val graphics = GraphicsContext(view)
        val layer = graphics.createGraphicsLayer()
        try {
            GlRenderer.release()
            assumeTrue(GlRenderer.supported())
            test(layer)
        } finally {
            GlRenderer.release()
            graphics.releaseGraphicsLayer(layer)
        }
    }
}
